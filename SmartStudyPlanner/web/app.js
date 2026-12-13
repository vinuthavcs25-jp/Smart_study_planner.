const $=id=>document.getElementById(id);
const today=new Date(); $('today').textContent=today.toLocaleDateString(undefined,{weekday:'short',month:'short',day:'numeric',year:'numeric'});
async function request(url,options={}){const r=await fetch(url,options);if(!r.ok)throw new Error(await r.text());return r.json();}
function body(data){return new URLSearchParams(data);}
async function refresh(){
 const [tasks,exams]=await Promise.all([request('/api/tasks'),request('/api/exams')]);
 const done=tasks.filter(t=>t.done).length;
 $('totalTasks').textContent=tasks.length;$('doneTasks').textContent=done;$('examCount').textContent=exams.length;
 $('progress').textContent=(tasks.length?Math.round(done/tasks.length*100):0)+'%';
 $('taskList').innerHTML=tasks.length?tasks.map(t=>`<div class="task-item ${t.done?'done':''}"><input class="check" type="checkbox" ${t.done?'checked':''} onchange="toggleTask('${t.id}')"><div class="item-info"><b>${safe(t.title)}</b><small>${safe(t.subject)}${t.date?' · '+safe(t.date):''}</small></div><button class="delete" onclick="deleteTask('${t.id}')">×</button></div>`).join(''):'<p class="empty">No tasks yet. Add your first study task above!</p>';
 $('examList').innerHTML=exams.length?exams.sort((a,b)=>a.date.localeCompare(b.date)).map(e=>`<div class="exam-item"><div class="stat-icon orange">▣</div><div class="item-info"><b>${safe(e.subject)}</b><small>Exam date: ${safe(e.date)}</small></div></div>`).join(''):'<p class="empty">No exams added yet. Add your exam dates!</p>';
}
function safe(s){return String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
$('taskForm').addEventListener('submit',async e=>{e.preventDefault();await request('/api/tasks',{method:'POST',body:body({title:$('taskTitle').value,subject:$('taskSubject').value,date:$('taskDate').value})});e.target.reset();refresh();});
$('examForm').addEventListener('submit',async e=>{e.preventDefault();await request('/api/exams',{method:'POST',body:body({subject:$('examSubject').value,date:$('examDate').value})});e.target.reset();refresh();});
async function toggleTask(id){await request('/api/tasks/toggle',{method:'POST',body:body({id})});refresh();}
async function deleteTask(id){await request('/api/tasks/delete',{method:'POST',body:body({id})});refresh();}
refresh().catch(e=>alert('Could not load data. Make sure the Java server is running.'));


// Extra planner tools. These small personal tools save data in this browser.
const loadLocal=(key)=>JSON.parse(localStorage.getItem(key)||'[]');
const saveLocal=(key,value)=>localStorage.setItem(key,JSON.stringify(value));
function refreshExtras(){
 const schedules=loadLocal('studySchedules');
 $('scheduleList').innerHTML=schedules.length?schedules.map((x,i)=>`<div class="task-item"><div class="item-info"><b>${safe(x.day)} · ${safe(x.time)}</b><small>${safe(x.subject)}</small></div><button class="delete" onclick="removeLocal('studySchedules',${i})">×</button></div>`).join(''):'<p class="empty">Your weekly study plan will appear here.</p>';
 const subjects=loadLocal('subjectProgress');
 $('progressList').innerHTML=subjects.length?subjects.map((x,i)=>{let pct=Math.min(100,Math.round(x.done/x.total*100));return `<div class="progress-item"><div class="progress-label"><b>${safe(x.subject)}</b><span>${x.done}/${x.total} topics · ${pct}%</span></div><div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div><button class="delete progress-delete" onclick="removeLocal('subjectProgress',${i})">Remove</button></div>`}).join(''):'<p class="empty">Add a subject to track your syllabus.</p>';
 const examsCache=window.currentExams||[];
 $('countdownList').innerHTML=examsCache.length?examsCache.map(e=>{let days=Math.ceil((new Date(e.date+'T00:00:00')-new Date(new Date().toDateString()))/86400000);let label=days<0?'Date passed':days===0?'Today':days+' days left';return `<div class="countdown-item"><div class="countdown-date">${safe(e.date)}</div><div class="item-info"><b>${safe(e.subject)}</b><small>Exam countdown</small></div><strong>${label}</strong></div>`}).join(''):'<p class="empty">Add exams above to see your countdown.</p>';
}
window.removeLocal=(key,index)=>{let a=loadLocal(key);a.splice(index,1);saveLocal(key,a);refreshExtras();};
$('scheduleForm').addEventListener('submit',e=>{e.preventDefault();let a=loadLocal('studySchedules');a.push({day:$('scheduleDay').value,time:$('scheduleTime').value,subject:$('scheduleSubject').value});saveLocal('studySchedules',a);e.target.reset();refreshExtras();});
$('progressForm').addEventListener('submit',e=>{e.preventDefault();let done=Number($('topicsDone').value),total=Number($('topicsTotal').value);if(total<1||done>total){alert('Completed topics cannot be greater than total topics.');return;}let a=loadLocal('subjectProgress');a.push({subject:$('progressSubject').value,done,total});saveLocal('subjectProgress',a);e.target.reset();refreshExtras();});
$('quickNotes').value=localStorage.getItem('plannerNotes')||'';
$('saveNotes').addEventListener('click',()=>{localStorage.setItem('plannerNotes',$('quickNotes').value);$('noteStatus').textContent='✓ Notes saved successfully in this browser.';});
let remaining=25*60,timer=null;
function showTimer(){let m=Math.floor(remaining/60),s=remaining%60;$('timerDisplay').textContent=String(m).padStart(2,'0')+':'+String(s).padStart(2,'0');}
$('startTimer').addEventListener('click',()=>{if(timer)return;timer=setInterval(()=>{if(remaining>0){remaining--;showTimer();}else{clearInterval(timer);timer=null;alert('Focus session complete! Take a short break.');}},1000);});
$('pauseTimer').addEventListener('click',()=>{clearInterval(timer);timer=null;});
$('resetTimer').addEventListener('click',()=>{clearInterval(timer);timer=null;remaining=25*60;showTimer();});
const originalRefresh=refresh;
refresh=async function(){await originalRefresh();window.currentExams=await request('/api/exams');refreshExtras();};
refresh().catch(()=>{});
