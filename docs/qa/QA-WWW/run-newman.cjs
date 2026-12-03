// Run from repository root. Retain assertion results without request/response payloads or credentials.
const fs = require('node:fs');
const path = require('node:path');
const { Script } = require('node:vm');

const collection = JSON.parse(fs.readFileSync('postman/CosmeticsShop.postman_collection.json', 'utf8'));
const environment = JSON.parse(fs.readFileSync('postman/CosmeticsShop.local.postman_environment.json', 'utf8'));
const items = collection.item.flatMap(folder => folder.item);
for (const item of items) {
    if (!item.event.some(event => event.listen === 'test' && event.script.exec.some(line => line.includes('pm.test(')))) {
        throw new Error('Request thiếu assertion: ' + item.name);
    }
    for (const event of item.event) new Script(event.script.exec.join('\n'));
}
for (const event of collection.event) new Script(event.script.exec.join('\n'));
if (environment.values.some(entry => entry.type === 'secret' && entry.value)) throw new Error('Environment mẫu chứa giá trị bí mật.');

const toolDir = path.resolve(process.env.QA_WWW_TOOL_DIR || 'target/qa-www-tools');
const Ajv = require(path.join(toolDir, 'node_modules/ajv-draft-04'));
const schema = JSON.parse(fs.readFileSync(path.join(toolDir, 'collection-schema.json'), 'utf8'));
const ajv = new Ajv({ strict: false, logger: false });
if (!ajv.validate(schema, collection)) throw new Error(JSON.stringify(ajv.errors));
console.log('Postman Collection v2.1 hợp lệ. Số request: ' + items.length);
if (process.argv.includes('--validate')) return;

const site = process.env.QA_WWW_SITE;
const password = process.env.QA_WWW_PASSWORD;
if (!/^http:\/\/127\.0\.0\.1:\d{4,5}$/.test(site || '') || !password) throw new Error('Fixture HTTP chưa sẵn sàng.');
for (const entry of environment.values) {
    if (entry.key === 'baseUrl') entry.value = site;
    if (entry.key === 'qaFixture') entry.value = 'true';
    if (entry.type === 'secret') entry.value = password;
}

const newman = require(path.join(toolDir, 'node_modules/newman'));
const assertionCounts = { passed: 0, failed: 0, skipped: 0 };
newman.run({ collection, environment, ignoreRedirects: true, timeoutRequest: 10000, timeoutScript: 5000, reporters: [] },
    (err, summary) => {
        if (err || !summary) {
            console.error('Newman không khởi chạy được: ' + (err?.name || 'unknown'));
            process.exitCode = 1;
            return;
        }
        const executions = summary.run.executions.map(item => ({
            request: item.item.name,
            status: item.response?.code ?? null,
            assertions: (item.assertions || []).map(assertion => {
                const result = assertion.skipped ? 'skipped' : assertion.error ? 'failed' : 'passed';
                assertionCounts[result]++;
                return { name: assertion.assertion, result };
            })
        }));
        const failures = summary.run.failures.map(failure => ({
            request: failure.source?.name || null,
            event: failure.at,
            test: failure.error?.test || null,
            type: failure.error?.name || null
        }));
        const report = { plannedRequests: items.length, executedRequests: executions.length, assertionCounts, failures, executions };
        fs.writeFileSync(process.argv[2], JSON.stringify(report, null, 2) + '\n');
        console.log(JSON.stringify({ executedRequests: executions.length, assertionCounts, failures }, null, 2));
        process.exitCode = failures.length || executions.length !== items.length ? 1 : 0;
    });
