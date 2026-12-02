// Run with node docs/audit/tools/inventory.cjs from the repository root.
// Reads tracked files; writes only the two database inventories in docs/audit.
const fs = require('node:fs');
const cp = require('node:child_process');
const base = 'docs/audit/';
const files = cp.execFileSync('git',['ls-files','-z'],{encoding:'utf8'}).split('\0').filter(p=>p && !p.startsWith(base));
const read = p => fs.readFileSync(p,'utf8').replace(/\r/g,'');
const line = (s,i) => s.slice(0,i).split('\n').length;
const word = (s,n) => new RegExp('\\b'+n+'\\b','i').test(s);
const compact = s => s.trim().replace(/\s+/g,' ');
const meta = Object.fromEntries(read(base+'tools/tables.tsv').trim().split('\n').map(l=>[l.split('\t')[0],l.split('\t').slice(1)]));
const tables = new Map();
const queries = [];
const ddl = files.filter(p=>/^src\/main\/resources\/db\/.*\.sql$/.test(p)).sort((a,b)=>+a.match(/\/V(\d+)/)[1]-b.match(/\/V(\d+)/)[1]);
function parts(s,sep) {
    let start=0, depth=0, quote='';
    const out=[];
    for(let i=0;i<s.length;i++){
        const c=s[i];
        if(quote){if(c===quote){if(s[i+1]===quote)i++;else quote='';}continue;}
        if(c==="'" || c==='"')quote=c;
        else if(c==='(')depth++;
        else if(c===')')depth--;
        else if(c===sep && depth===0){out.push([start,s.slice(start,i)]);start=i+1;}
    }
    out.push([start,s.slice(start)]);
    return out;
}
const constraints=[];
const overrides=new Map();
const roles=Object.fromEntries(read(base+'tools/column-roles.tsv').trim().split('\n').map(l=>{
    const [t,items]=l.split('\t');return [t,items.split('|')];
}));
for(const l of read(base+'tools/column-evidence.tsv').trim().split('\n')){
    const [t,ns,status,meaning,rawRef]=l.split('\t');
    const ref=rawRef.startsWith('src/')?rawRef:'src/main/java/com/beautyshop/'+rawRef;
    for(const n of ns.split(','))overrides.set(t+'.'+n,{status,meaning,ref});
}
for(const p of ddl){
    const src=read(p).replace(/--[^\n]*/g,m=>' '.repeat(m.length));
    for(const [at,raw] of parts(src,';')){
        const s=raw.trim(), start=at+raw.indexOf(s);
        const m=s.match(/^(CREATE|ALTER)\s+TABLE\s+(\w+)\s*/i);
        if(!m){if(s)queries.push({p,ln:line(src,start),s:compact(s),scope:'migration'});continue;}
        const [,op,t]=m;
        let body=s.slice(m[0].length), off=start+m[0].length;
        if(op==='CREATE'){tables.set(t,new Map());off++;body=body.slice(1,body.lastIndexOf(')'));}
        for(const [i,chunk] of parts(body,',')){
            const c=compact(chunk), ref=p+':'+line(src,off+i+chunk.search(/\S/));
            const def=c.match(/^(?:(ADD|MODIFY|ALTER)\s+(?:COLUMN\s+)?)?(\w+)\s+(BIGINT|INT|SMALLINT|TINYINT|VARCHAR|CHAR|TEXT|LONGTEXT|DATETIME|TIMESTAMP|DECIMAL|BOOLEAN|ENUM|DATE|BINARY|VECTOR|SET DEFAULT)\b/i);
            if(def && !/^(KEY|INDEX|CONSTRAINT|FOREIGN|PRIMARY|CHECK|UNIQUE|VECTOR INDEX)\b/i.test(c)){
                const [,action,n]=def;
                const cols=tables.get(t);
                if(action==='MODIFY'||action==='ALTER'){
                    const x=cols.get(n); if(!x)throw Error(c);
                    x.def=action==='ALTER'?x.def.replace(/\s+DEFAULT\s+\S+/i,'')+' '+c.slice(c.indexOf('DEFAULT')):c.replace(/^MODIFY COLUMN /i,'');
                    x.changes.push(ref);
                }else{
                    if(cols.has(n))throw Error('duplicate '+t+'.'+n);
                    cols.set(n,{def:c.replace(/^ADD (COLUMN )?/i,''),decl:ref,changes:[]});
                }
            }else if(/^(?:ADD )?(CONSTRAINT|PRIMARY|UNIQUE|KEY|INDEX|FOREIGN|CHECK|VECTOR INDEX)\b/i.test(c)){
                constraints.push({t,c,ref});
            }else if(/^DROP INDEX /i.test(c)){
                const name=c.split(' ').pop();const k=constraints.findIndex(o=>o.t===t && word(o.c,name));if(k<0)throw Error(c);constraints.splice(k,1);
            }else throw Error('Unparsed '+ref+' '+c);
        }
    }
}
if(Object.keys(meta).length!==tables.size || [...tables.keys()].some(t=>!meta[t]))throw Error('Table descriptions out of sync');
const orm=[];
const corpus=files.filter(p=>/^src\/(main|test)\/java\/.*\.java$/.test(p)||/^scripts\/.*\.(ps1|py|sql|js)$/.test(p));
for(const p of corpus){
    const s=read(p);
    if(p.includes('/model/')){
        const own=s.match(/@Table\(name\s*=\s*"(\w+)"/)?.[1];
        const hosts=own?[own]:p.includes('/MucDanhMucSanPhamThuongHieu.')?['san_pham','danh_muc','thuong_hieu']:[];
        for(const m of s.matchAll(/@(?:Join)?Column\(name\s*=\s*"(\w+)"([^\n]*)/g)){
            const field=s.slice(m.index+m[0].length).match(/^\s*(?:@[^\n]+\s+)*private\s+[\w.<>\[\]]+\s+(\w+)\s*;/)?.[1];
            const accesses=[];
            if(field)s.split('\n').forEach((l,i)=>{
                if(word(l,field) && !l.trim().startsWith('@') && !l.trim().startsWith('private '))
                    accesses.push(p+':'+(i+1));
            });
            for(const t of hosts)orm.push({t,n:m[1],ref:p+':'+line(s,m.index),w:!m[2].includes('insertable = false'),accesses});
        }
    }
    const scope=p.startsWith('src/main')?'app':p.startsWith('src/test')?'test':'script';
    const pattern=p.endsWith('.java')?/"""([\s\S]*?)"""|"((?:\\.|[^"\\\n])*)"/g:/([^\n]+)/g;
    for(const m of s.matchAll(pattern)){
        const raw=m[1]??m[2], q=compact(raw);
        if(/\b(SELECT|INSERT(?: IGNORE)? INTO|UPDATE|DELETE FROM|JOIN|FROM|REPLACE INTO)\b/i.test(q))
            queries.push({p,ln:line(s,m.index)+line(raw,Math.max(0,raw.search(/\S/)))-1,s:q,scope});
    }
}
function refs(t,n){
    const r=[],w=[],other=[],wide=[];
    for(const {p,ln,s,scope} of queries){
        const mentions=[...s.matchAll(/\b(?:FROM|JOIN|UPDATE|INTO|ON)\s+(\w+)(?:\s+(?:AS\s+)?(\w+))?/gi)];
        if(!word(s,t))continue;
        const write=s.match(/\b(?:INSERT(?: IGNORE)? INTO|REPLACE INTO|UPDATE)\s+(\w+)\s*(?:\(([^)]*)\)|(?:\w+\s+)?SET\s+(.+?)(?:\s+WHERE\b|$))/i);
        const target=write && write[1].toLowerCase()===t;
        const positional=new RegExp('\\b(?:INSERT(?: IGNORE)?|REPLACE) INTO '+t+'\\s+VALUES\\s*\\(','i').test(s);
        const set=positional || target && (write[2]?word(write[2],n):new RegExp('(?:^|,)\\s*(?:\\w+\\.)?'+n+'\\s*=','i').test(write[3]));
        const tableNames=[...tables.keys()].filter(k=>new RegExp('\\b(?:FROM|JOIN|UPDATE|INTO)\\s+'+k+'\\b','i').test(s));
        const aliases=[t,...mentions.filter(m=>m[1]===t&&m[2]).map(m=>m[2])];
        const qualified=aliases.some(a=>new RegExp('\\b'+a+'\\.'+n+'\\b','i').test(s));
        const searchable=target && write[2]?s.slice(s.indexOf(write[2])+write[2].length+1):s;
        const uniqueSource=tableNames.includes(t) && tableNames.filter(k=>tables.get(k).has(n)).length===1;
        const rd=(/\b(?:SELECT|WHERE|JOIN)\b/i.test(searchable) && (qualified || uniqueSource && word(target?(searchable.split(/\bWHERE\b/i)[1]||''):searchable,n)));
        const ref=p+':'+ln;
        if(scope==='app'){if(set)w.push(ref);if(rd)r.push(ref);
            if(!rd && !set && (word(s,n)||/\bSELECT\s+(?:\w+\.)?\*/i.test(s)))wide.push(ref);
        }else if(set||rd)other.push(scope+' '+ref);
    }
    return [r,w,other,wide].map(x=>[...new Set(x)]);
}
const template=t=>'src/main/resources/templates/'+meta[t][1]+'.html';
const quote=s=>'"'+String(s).replaceAll('"','""')+'"';
const header=['bang','cot','dinh_nghia','nghiep_vu','muc_dich','trang_thai','khai_bao','sua_ddl','doc_SQL','ghi_SQL','anh_xa_ORM','tham_chieu_chua_phan_giai','migration_test_script','rang_buoc','giao_dien','trung_lap','anh_huong_neu_bo','de_xuat','bang_chung_nghiep_vu','ghi_tu_dong'];
const rows=[];
let md='# Kiểm toán schema MariaDB\n\nPhạm vi là bảng ứng dụng trong SQL do dự án quản lý. Mỗi hàng bên dưới có một bản ghi CSV cùng khóa (bảng, cột). CSV lưu đường dẫn đầy đủ tới các literal SQL, khai báo JPA, test, script, migration và ràng buộc. Số dòng SQL trỏ tới đầu literal. Dấu “?” nghĩa là chưa phân giải được luồng đó. ORM chỉ chứng minh ánh xạ, không chứng minh một giá trị được hiển thị hoặc ảnh hưởng quyết định. Không suy ra kết luận xóa từ số lần xuất hiện.\n\n';
const stats={};
for(const [t,cols] of tables){
    const [purpose,ui]=meta[t];if(ui!=='-'&&!fs.existsSync(template(t)))throw Error('Missing UI '+t);
    const links=[...new Set([...constraints.filter(c=>c.t===t).map(c=>c.c),...[...cols.values()].map(c=>c.def)]
        .flatMap(s=>[...s.matchAll(/REFERENCES\s+(\w+)/gi)].map(m=>m[1])))];
    const tableClass=(t==='danh_gia'||t.includes('sao_luu')||t.startsWith('dieu_phoi_')||t==='lich_su_dong_y')?'INFRASTRUCTURE':'KEEP';
    md+='\n## '+t+'\n\n**'+tableClass+' ở cấp bảng.** '+purpose+'. Khai báo tại '+[...cols.values()][0].decl+'. '+(ui==='-'?'Dữ liệu hậu trường.':'Màn hình của quy trình: '+template(t)+'.')+(links.length?' Khóa ngoại tới '+links.join(', ')+'.':'')+'\n\n| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |\n|---|---|---|---|\n';
    if(roles[t]?.length!==cols.size)throw Error('Field descriptions out of sync: '+t);
    let fieldIndex=0;
    for(const [n,col] of cols){
        const [r,w,other,wide]=refs(t,n), mappings=orm.filter(a=>a.t===t && a.n===n);
        if(t.startsWith('pham_vi_phieu_')){
            const repo='src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java:';
            r.push(repo+'272');w.push(repo+'290');
            if(n==='ma_phieu_giam_gia')r.push(repo+'288');
        }
        if(t==='tac_vu_sao_luu')r.push('src/main/java/com/beautyshop/backup/QuanLySaoLuu_Service.java:41');
        if(t==='don_hang' && ['ten_nguoi_nhan','sdt_nguoi_nhan','dia_chi_khi_dat','phi_chuan','giam_van_chuyen'].includes(n))
            r.push('src/main/java/com/beautyshop/repository/DonHang_Repository.java:192');
        const cs=constraints.filter(o=>o.t===t && word(o.c.split(/\bREFERENCES\b/i)[0],n) || new RegExp('REFERENCES\\s+'+t+'\\s*\\([^)]*\\b'+n+'\\b','i').test(o.c)).map(o=>o.ref+' '+o.c);
        for(const [nt,ncols] of tables)for(const x of ncols.values())if(new RegExp('REFERENCES\\s+'+t+'\\s*\\([^)]*\\b'+n+'\\b','i').test(x.def))cs.push(x.decl+' '+nt+'.'+x.def);
        const intrinsic=/PRIMARY KEY|UNIQUE|REFERENCES|CHECK/i.test(col.def);
        let status='UNCERTAIN',dup='Chưa chứng minh tương đương', effect='Cần xác minh đường sử dụng trước khi thay schema', decision='Giữ trong baseline';
        if(r.length||cs.length||intrinsic){status='KEEP';effect=r.length?'Truy vấn hoặc điều kiện đọc phải thay đổi':'Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan';}
        if(mappings.length){effect='Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding';if(!r.length && !intrinsic && !cs.length)status='UNCERTAIN';}
        if(t==='danh_gia'||t.startsWith('dieu_phoi_')||t.includes('sao_luu')){status='INFRASTRUCTURE';effect=t==='danh_gia'?'Mất dữ liệu lịch sử hoặc thay đổi bản sao D32':'Thay đổi điều phối, kiểm chứng hoặc audit vận hành';}
        if(t==='nguoi_dung' && ['nha_cung_cap_oauth','ma_danh_tinh_oauth'].includes(n)){status='REDUNDANT';dup='Cặp V6 được backfill vào danh_tinh_oauth tại V7:17–19';effect='Ảnh hưởng snapshot V6, CHECK/UNIQUE và rollback';decision='Đối chiếu toàn bộ cặp trước migration mới';}
        if(t==='gio_hang'&&n==='ngay_cap_nhat'){status='INEFFECTIVE';effect='Mất mốc sửa giỏ cho vận hành; kiểm tra locking và external readers';decision='Đo hai UPDATE và kiểm tra người đọc ngoài ứng dụng';}
        if(t==='chi_muc_tu_van' && ['loai_nguon','ma_nguon','thu_tu'].includes(n)){status='REDUNDANT';dup='Tách từ ma_doan tại ChiMucVector_Repository.apply';effect='Đổi cấu trúc chỉ mục và công cụ kiểm tra nguồn';decision='Xác minh nhu cầu truy vấn metadata và thử reindex';}
        if(t==='bien_the_san_pham' && ['ma_lo_minh_hoa','han_su_dung_minh_hoa'].includes(n)){status='KEEP';effect='Mất thông tin tham khảo SKU lịch sử, xem INVENTORY-UI-01';}
        const prop=n.replace(/_(\w)/g,(_,c)=>c.toUpperCase());
        const html=ui==='-'?[]:read(template(t)).split('\n');
        const binding=html.findIndex(s=>s.includes('.'+prop) && new RegExp('\\.'+prop+'\\b').test(s));
        const usage=ui==='-'?'Hậu trường':binding>=0?'Thuộc tính cùng tên trong view '+template(t)+':'+(binding+1):'Quy trình '+ui+'; liên kết riêng của cột chưa xác nhận';
        const ov=overrides.get(t+'.'+n);
        if(ov){status=ov.status;if(effect.startsWith('Cần xác minh')&&status!=='UNCERTAIN')effect='Mất dữ liệu phục vụ: '+ov.meaning;}
        const meaning=roles[t][fieldIndex++];
        const automatic=[];
        if(/\bDEFAULT\b|AUTO_INCREMENT/.test(col.def))automatic.push('DDL '+(col.changes.at(-1)||col.decl));
        for(const q of queries)if(q.scope==='migration' && q.s.startsWith('CREATE TRIGGER') && word(q.s,t) && q.s.includes('SET NEW.'+n+' ='))automatic.push(q.p+':'+q.ln);
        rows.push([t,n,col.def,purpose,meaning,status,col.decl,col.changes.join(' | '),[...new Set(r)].join(' | '),w.join(' | '),mappings.map(a=>a.ref+(a.w?' (ánh xạ)':' (chỉ đọc)')+' '+a.accesses.join(' ')).join(' | '),wide.join(' | '),other.join(' | '),cs.join(' | '),usage,dup,effect,decision,ov?.ref||'',automatic.join(' | ')]);
        const short=s=>s?.split('/').pop()||'?';
        md+='| '+n+' · '+meaning+' | '+status+' | '+short(r[0])+' / '+short(w[0])+(mappings.length?' · ORM '+short(mappings[0].ref):'')+(automatic.length?' · DB '+short(automatic.at(-1)):'')+(ov?' · '+short(ov.ref):'')+' | '+effect+' |\n';
        stats[status]=(stats[status]||0)+1;
    }
}
fs.writeFileSync(base+'database_column_inventory.csv','\uFEFF'+[header,...rows].map(row=>row.map(quote).join(',')).join('\r\n')+'\r\n');
fs.writeFileSync(base+'01_DATABASE_AUDIT.md',md+'\n'+read(base+'tools/storage-notes.md'));
console.log({tables:tables.size,columns:rows.length,stats,queries:queries.length});

