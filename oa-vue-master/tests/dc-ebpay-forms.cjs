// Run: node tests/dc-ebpay-forms.cjs [path/to/vue-template-compiler/browser.js]
const assert = require('assert');
const fs = require('fs');
const path = require('path');
const compiler = require(process.argv[2] || 'vue-template-compiler');
function load(name) {
  const source = fs.readFileSync(path.join(__dirname, '../src/components/page/Drawer/', name + '.vue'), 'utf8');
  const component = compiler.parseComponent(source);
  assert.deepStrictEqual(compiler.compile(component.template.content).errors, []);
  const options = new Function(component.script.content.replace('export default', 'return'))();
  const instance = options.data();
  Object.assign(instance, options.methods, {
    baseURL: '', site: { taskStart: '/start' }, modelId: 'model', modelKey: 'dcEbpayReleaseProcess',
    $message: { error: message => { instance.error = message; }, warning: message => { instance.error = message; }, success() {} },
    $post: (url, body) => { instance.submitted = JSON.parse(body.detail)[0]; return Promise.resolve({ code: 0 }); },
    $emit() {}
  });
  return instance;
}
function release() {
  const form = load('dcForm');
  form.ruleForm.title = '发布测试';
  form.changeJob(true, { jobName: 'service-a', projectName: 'EBPAY', jobId: 1, actionType: 'update' });
  form.rightList[0][2].value = 'abc123';
  return form;
}
function fields(form) { return Object.fromEntries(form.submitted.map(row => [row.id, row.value])); }
let form = release();
assert.strictEqual(form.ruleForm.needDbaSupport, false);
assert.strictEqual(form.ruleForm.hasMiddlewareChange, false);
form.submitForm();
assert.strictEqual(fields(form).needDbaSupport, false);
assert.strictEqual(fields(form).dbaDocumentUrl, '');
form = release();
form.ruleForm.needDbaSupport = true;
for (const url of ['', 'not-url', 'javascript:alert(1)', 'ftp://example.com/doc']) {
  form.ruleForm.dbaDocumentUrl = url;
  form.submitForm();
  assert.ok(form.error);
  assert.strictEqual(form.submitted, undefined);
}
form.ruleForm.dbaDocumentUrl = 'https://example.com/db?release=1&env=uat';
form.ruleForm.hasMiddlewareChange = true;
form.ruleForm.middlewareChangeContent = '   ';
form.submitForm();
assert.strictEqual(form.submitted, undefined);
form.ruleForm.middlewareChangeContent = '更新 nacos；文档 https://example.com/change';
form.submitForm();
assert.strictEqual(fields(form).dbaDocumentUrl, form.ruleForm.dbaDocumentUrl);
assert.strictEqual(fields(form).middlewareChangeContent, form.ruleForm.middlewareChangeContent);
form.ruleForm.needDbaSupport = false;
form.ruleForm.hasMiddlewareChange = false;
form.submitForm();
assert.strictEqual(fields(form).dbaDocumentUrl, '');
assert.strictEqual(fields(form).middlewareChangeContent, '');
form = load('serverConfigChangeForm');
form.ruleForm.title = '安全组变更';
form.ruleForm.info = '安全组规则更改';
form.ruleForm.rules = '新增';
form.addRow();
assert.strictEqual(form.ruleForm.dateList[0].publicIp, '');
assert.strictEqual(form.ruleForm.dateList[1].publicIp, '');
form.ruleForm.dateList.forEach((row, index) => Object.assign(row, {
  host: 'server-' + index, publicIp: '203.0.113.' + (index + 1), ip: '10.0.0.1', port: '443', remark: 'HTTPS'
}));
form.submitForm();
assert.ok(fields(form).content.includes('服务器主机名: server-0 服务器外网IP: 203.0.113.1 IP: 10.0.0.1'));
assert.ok(fields(form).content.includes('服务器外网IP: 203.0.113.2'));
form.deleteRow(0);
assert.strictEqual(form.ruleForm.dateList.length, 1);
console.log('PASS: Vue templates, defaults, conditional validation, URL persistence, stale-field suppression, server IP rows');

// DC-ebpay 的旧 / 空表单配置不得将页面切换为通用表单。
const drawer = compiler.parseComponent(fs.readFileSync(path.join(__dirname, '../src/components/page/Drawer/drawer.vue'), 'utf8'));
assert.deepStrictEqual(compiler.compile(drawer.template.content).errors, []);
const resolveForm = new Function(drawer.script.content.match(/resolvedFormComponent\(\) \{([\s\S]*?)\n    \},/)[1]);
for (const fallback of ['', null, 'processForm', 'legacyForm']) {
  assert.strictEqual(resolveForm.call({ modelKey: 'dcEbpayReleaseProcess', which_to_show: fallback }), 'dcForm');
}
assert.strictEqual(resolveForm.call({ modelKey: 'dcNexusReleaseProcess', which_to_show: 'dcNexusReleaseForm' }), 'dcNexusReleaseForm');
(async () => {
  const retryForm = release();
  retryForm.$post = () => Promise.reject(new Error('模拟网络失败'));
  retryForm.submitForm();
  assert.strictEqual(retryForm.disabled, true);
  await new Promise(resolve => setImmediate(resolve));
  assert.strictEqual(retryForm.disabled, false);
  assert.strictEqual(retryForm.error, '模拟网络失败');
  console.log('PASS: dedicated form fallback protection and failed-submit button recovery');
})().catch(error => { console.error(error); process.exitCode = 1; });
