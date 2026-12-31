import { createHash } from 'node:crypto';
import { readFile } from 'node:fs/promises';

const { GITHUB_REF_NAME: tag, GITHUB_REPOSITORY: repository,
    MODRINTH_PROJECT_ID: project, MODRINTH_TOKEN: token } = process.env;
if (!token) throw new Error('Configure the MODRINTH_TOKEN repository secret.');
const properties = Object.fromEntries((await readFile('gradle.properties', 'utf8'))
    .split(/\r?\n/).filter(line => line.includes('=')).map(line => line.split('=')));
const minecraft = properties.minecraft_version;
const filename = `${properties.archives_base_name}-${tag}+mc${minecraft}.jar`;
const jar = await readFile(`dist/${filename}`);
const sha512 = createHash('sha512').update(jar).digest('hex');
const headers = { Authorization: token, 'User-Agent': `${repository}/release (https://github.com/${repository})` };

async function api(path, options = {}) {
    const response = await fetch(`https://api.modrinth.com/v2/${path}`, { ...options, headers, redirect: 'error' });
    if (!response.ok) throw new Error(`Modrinth ${response.status}: ${await response.text()}`);
    return response.json();
}

const versions = await api(`project/${project}/version`);
const existing = versions.filter(version => version.version_number === tag);
if (existing.length) {
    if (existing.length !== 1 || !existing[0].files.some(file => file.primary && file.hashes.sha512 === sha512)) {
        throw new Error(`Version ${tag} already exists with conflicting files.`);
    }
    console.log(`Verified existing Modrinth version ${tag}.`);
} else {
    const form = new FormData();
    form.append('data', JSON.stringify({
        project_id: project, name: tag, version_number: tag, version_type: 'release',
        changelog: await readFile('release-notes.md', 'utf8'), featured: false,
        game_versions: [minecraft], loaders: ['fabric'], file_parts: ['jar'], primary_file: 'jar',
        // Fabric API, Mod Menu and Pane
        dependencies: ['P7dR8mSH', 'mOgUt4GM', 'bXdRPjye'].map(project_id => ({
            project_id, dependency_type: 'required'
        }))
    }));
    form.append('jar', new Blob([jar], { type: 'application/java-archive' }), filename);
    const created = await api('version', { method: 'POST', body: form });
    console.log(`Published Modrinth version ${created.id}.`);
}
