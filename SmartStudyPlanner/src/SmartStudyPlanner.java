import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.Executors;

public class SmartStudyPlanner {
    private static final Path DATA = Paths.get("data");
    private static final Path TASKS = DATA.resolve("tasks.txt");
    private static final Path EXAMS = DATA.resolve("exams.txt");

    static class StudyTask {
        String id, title, subject, date;
        boolean done;
        StudyTask(String id, String title, String subject, String date, boolean done) {
            this.id=id; this.title=title; this.subject=subject; this.date=date; this.done=done;
        }
        String json() {
            return "{\"id\":\""+esc(id)+"\",\"title\":\""+esc(title)+"\",\"subject\":\""+esc(subject)+
                   "\",\"date\":\""+esc(date)+"\",\"done\":"+done+"}";
        }
    }
    static class Exam {
        String id, subject, date;
        Exam(String id, String subject, String date) { this.id=id; this.subject=subject; this.date=date; }
        String json() {
            return "{\"id\":\""+esc(id)+"\",\"subject\":\""+esc(subject)+"\",\"date\":\""+esc(date)+"\"}";
        }
    }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(DATA);
        if (!Files.exists(TASKS)) Files.createFile(TASKS);
        if (!Files.exists(EXAMS)) Files.createFile(EXAMS);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/", SmartStudyPlanner::handle);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("Smart Study Planner is running at http://localhost:8080");
        System.out.println("Keep this window open. Press Ctrl+C to stop.");
    }

    private static void handle(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();
            if (path.equals("/api/tasks") && method.equals("GET")) {
                send(ex, 200, listTasksJson(), "application/json; charset=utf-8"); return;
            }
            if (path.equals("/api/exams") && method.equals("GET")) {
                send(ex, 200, listExamsJson(), "application/json; charset=utf-8"); return;
            }
            if (path.equals("/api/tasks") && method.equals("POST")) {
                Map<String,String> p = params(readBody(ex));
                String title=p.getOrDefault("title","").trim(), subject=p.getOrDefault("subject","").trim(), date=p.getOrDefault("date","");
                if (title.isEmpty() || subject.isEmpty()) { send(ex,400,"Missing task details","text/plain"); return; }
                StudyTask t = new StudyTask(UUID.randomUUID().toString(), title, subject, date, false);
                List<String> lines = Files.readAllLines(TASKS); lines.add(pack(t.id)+"|"+pack(t.title)+"|"+pack(t.subject)+"|"+pack(t.date)+"|false");
                Files.write(TASKS, lines); send(ex,200,t.json(),"application/json; charset=utf-8"); return;
            }
            if (path.equals("/api/exams") && method.equals("POST")) {
                Map<String,String> p = params(readBody(ex));
                String subject=p.getOrDefault("subject","").trim(), date=p.getOrDefault("date","");
                if (subject.isEmpty() || date.isEmpty()) { send(ex,400,"Missing exam details","text/plain"); return; }
                Exam e = new Exam(UUID.randomUUID().toString(),subject,date);
                List<String> lines=Files.readAllLines(EXAMS); lines.add(pack(e.id)+"|"+pack(e.subject)+"|"+pack(e.date));
                Files.write(EXAMS,lines); send(ex,200,e.json(),"application/json; charset=utf-8"); return;
            }
            if (path.equals("/api/tasks/toggle") && method.equals("POST")) {
                String id=params(readBody(ex)).getOrDefault("id","");
                List<StudyTask> tasks=readTasks(); boolean found=false;
                for (StudyTask t:tasks) if (t.id.equals(id)) { t.done=!t.done; found=true; }
                saveTasks(tasks); send(ex,found?200:404,"{\"ok\":"+found+"}","application/json"); return;
            }
            if (path.equals("/api/tasks/delete") && method.equals("POST")) {
                String id=params(readBody(ex)).getOrDefault("id","");
                List<StudyTask> tasks=readTasks(); tasks.removeIf(t -> t.id.equals(id)); saveTasks(tasks);
                send(ex,200,"{\"ok\":true}","application/json"); return;
            }
            if (path.equals("/")) path="/index.html";
            Path file=Paths.get("web"+path).normalize();
            if (!file.startsWith(Paths.get("web")) || !Files.exists(file) || Files.isDirectory(file)) {
                send(ex,404,"Not found","text/plain"); return;
            }
            String type = path.endsWith(".css")?"text/css; charset=utf-8":
                         path.endsWith(".js")?"application/javascript; charset=utf-8":"text/html; charset=utf-8";
            byte[] bytes=Files.readAllBytes(file);
            ex.getResponseHeaders().set("Content-Type",type);
            ex.sendResponseHeaders(200,bytes.length);
            try(OutputStream out=ex.getResponseBody()){out.write(bytes);}
        } catch(Exception e) {
            send(ex,500,"Server error: "+e.getMessage(),"text/plain; charset=utf-8");
        }
    }

    private static List<StudyTask> readTasks() throws IOException {
        List<StudyTask> out=new ArrayList<>();
        for(String line:Files.readAllLines(TASKS)) {
            String[] a=line.split("\\|",-1);
            if(a.length==5) out.add(new StudyTask(unpack(a[0]),unpack(a[1]),unpack(a[2]),unpack(a[3]),Boolean.parseBoolean(a[4])));
        }
        return out;
    }
    private static List<Exam> readExams() throws IOException {
        List<Exam> out=new ArrayList<>();
        for(String line:Files.readAllLines(EXAMS)) {
            String[] a=line.split("\\|",-1);
            if(a.length==3) out.add(new Exam(unpack(a[0]),unpack(a[1]),unpack(a[2])));
        }
        return out;
    }
    private static String listTasksJson() throws IOException {
        StringJoiner j=new StringJoiner(",","[","]"); for(StudyTask t:readTasks()) j.add(t.json()); return j.toString();
    }
    private static String listExamsJson() throws IOException {
        StringJoiner j=new StringJoiner(",","[","]"); for(Exam e:readExams()) j.add(e.json()); return j.toString();
    }
    private static void saveTasks(List<StudyTask> tasks) throws IOException {
        List<String> lines=new ArrayList<>();
        for(StudyTask t:tasks) lines.add(pack(t.id)+"|"+pack(t.title)+"|"+pack(t.subject)+"|"+pack(t.date)+"|"+t.done);
        Files.write(TASKS,lines);
    }
    private static String readBody(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
    }
    private static Map<String,String> params(String s) throws UnsupportedEncodingException {
        Map<String,String> m=new HashMap<>();
        for(String pair:s.split("&")) { if(pair.isEmpty()) continue; String[] a=pair.split("=",2);
            m.put(URLDecoder.decode(a[0],"UTF-8"),a.length>1?URLDecoder.decode(a[1],"UTF-8"):""); }
        return m;
    }
    private static String pack(String s) { return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
    private static String unpack(String s) { return new String(Base64.getUrlDecoder().decode(s),StandardCharsets.UTF_8); }
    private static String esc(String s) { return s.replace("\\\\","\\\\\\\\").replace("\"","\\\\\"").replace("\\n","\\\\n").replace("\\r",""); }
    private static void send(HttpExchange ex,int code,String body,String type) throws IOException {
        byte[] b=body.getBytes(StandardCharsets.UTF_8); ex.getResponseHeaders().set("Content-Type",type);
        ex.sendResponseHeaders(code,b.length); try(OutputStream o=ex.getResponseBody()){o.write(b);}
    }
}
