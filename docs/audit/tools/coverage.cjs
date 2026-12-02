// Index repository evidence without collecting configuration values or file contents.
const fs=require('node:fs'), cp=require('node:child_process'), crypto=require('node:crypto');
const root='docs/audit/';
const paths=cp.execFileSync('git',['ls-files','-z'],{encoding:'utf8'}).split('\0').filter(p=>p&&!p.startsWith(root));
const nodes=fs.readFileSync(root+'tools/java-inventory.tsv','utf8').trim().split(/\r?\n/).map(l=>l.split('\t'));
const groups=new Map(), duplicate=new Map(), src=new Map();
for(const p of paths){
    const b=fs.readFileSync(p), top=p.split('/')[0], k=p.startsWith('docs/')?p.split('/').slice(0,2).join('/'):p.startsWith('src/')?p.split('/').slice(0,3).join('/'):!p.includes('/')?'Gốc dự án':top;
    const g=groups.get(k)||[0,0];g[0]++;g[1]+=b.length;groups.set(k,g);
    if(b.length){const id=crypto.createHash('sha256').update(b).digest('hex');if(!duplicate.has(id))duplicate.set(id,[]);duplicate.get(id).push(p);}
    if(/^(src|scripts)\//.test(p)&&/\.(java|html|js|css|py|ps1|sql|properties)$/.test(p))src.set(p,b.toString('utf8'));
}
const byExt=p=>p.slice(p.lastIndexOf('.')+1);
let out='# Phụ lục phạm vi và điểm vào\n\nĐã duyệt '+paths.length+' đường dẫn Git trong baseline. Đọc byte và băm SHA-256 tệp khác rỗng để so sánh nội dung. Không đưa nội dung QA, dữ liệu người dùng hoặc cấu hình runtime vào phụ lục. Các bản vá, log và ảnh trong docs là bằng chứng lịch sử. Phân tích ngữ nghĩa tập trung vào bản chạy hiện tại.\n\n| Vùng | Tệp | Byte |\n|---|---:|---:|\n';
for(const [k,[n,b]] of [...groups].sort())out+='| '+k+' | '+n+' | '+b+' |\n';
out+='\n## Điểm vào Java và bộ kiểm thử\n\nMỗi dòng là một compilation unit. Cột cuối trỏ tới method qua annotation, gồm handler MVC, callback framework, factory, tác vụ nền và test. Xem java-inventory.tsv để lấy cả tên, dòng, modifier và annotation của từng method.\n\n| File | Kiểu | Method | Điểm vào (dòng) |\n|---|---:|---:|---|\n';
for(const p of [...src.keys()].filter(p=>p.endsWith('.java'))){
    const nn=nodes.filter(n=>n[0]===p), methods=nn.filter(n=>n[2]==='METHOD');
    out+='| '+p+' | '+nn.filter(n=>!['METHOD','CTOR'].includes(n[2])).length+' | '+methods.length+' | '+methods.filter(n=>/Mapping|Scheduled|Bean|Test|Listener|Override|Construct|ModelAttribute|Binder/.test(n[4])).map(n=>n[3]+':'+n[1]).join(', ')+' |\n';
}
out+='\n## Liên kết HTML, CSS và JavaScript\n\nĐầu mối là nơi đầu tiên trong mã ứng dụng dùng tên file hoặc tên view. Với view ghép động, trang lỗi theo mã HTTP, import CSS hoặc tên trùng, phải đối chiếu resolver. Kết quả rỗng giữ UNCERTAIN. Các file vendor có thể tự mô tả trong comment, vì vậy kết quả không chứng minh script đã chạy trong browser.\n\n| Tài nguyên | Đầu mối trong main |\n|---|---|\n';
for(const [p] of src){
    if(!p.startsWith('src/main/resources/')||!['html','js','css'].includes(byExt(p)))continue;
    const key=p.endsWith('.html')?p.split('templates/')[1].slice(0,-5):p.split('/').at(-1);
    const refs=[];
    for(const [a,b] of src){if(a===p||!a.startsWith('src/main/')||a.includes('/vendor/')||!b.includes(key))continue;refs.push(a+':'+(1+b.slice(0,b.indexOf(key)).split('\n').length-1));}
    out+='| '+p+' | '+(refs.slice(0,3).join(', ')||'Chưa phân giải')+' |\n';
}
out+='\n## Nội dung trùng byte\n\n'+[...duplicate.values()].filter(a=>a.length>1).length+' nhóm tệp khác rỗng có cùng SHA-256 trong baseline. Bản chụp trước/sau hoặc fixture trùng vẫn có thể là bằng chứng riêng. Sau đây là các nhóm có tài nguyên runtime và bản khác ngoài runtime (tối đa 12 ví dụ).\n\n';
const assets=[...duplicate.values()].filter(a=>a.length>1&&a.some(p=>p.startsWith('src/main/resources/static/')));
if(!assets.length)out+='Không thấy nhóm trùng byte chứa tài nguyên tĩnh runtime khác rỗng.\n';
for(const a of assets.slice(0,12))out+='- '+a.slice(0,3).join(' · ')+'\n';
fs.writeFileSync(root+'tools/coverage.md',out);
console.log('tracked',paths.length,'text files in runtime/test/scripts index',src.size,'groups of identical content',[...duplicate.values()].filter(a=>a.length>1).length);

