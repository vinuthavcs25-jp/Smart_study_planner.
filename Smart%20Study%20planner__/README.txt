SMART STUDY PLANNER__ | STUDYBLOOM
=================================

IMPORTANT: This ZIP is arranged so render.yaml and Dockerfile are at the
PROJECT ROOT. Do not upload the ZIP file itself to GitHub. Extract it first,
open the extracted folder, and upload the CONTENTS of this folder directly
into the ROOT of your GitHub repository. On GitHub's main page you should
see render.yaml, Dockerfile, README.txt, RUN-WINDOWS.bat, src/ and web/.
Do not put all these files inside an extra nested folder in the repository.

LOCAL RUN (Windows)
1. Install JDK 17 or newer.
2. Extract this ZIP to a folder.
3. Double-click RUN-WINDOWS.bat.
4. Open http://localhost:8080 in your browser.
5. Keep the command window open while using the app. Press Ctrl+C to stop.

PUBLIC DEPLOYMENT USING GITHUB + RENDER
1. Create a NEW GitHub repository, for example smart-study-planner.
2. Extract this ZIP on your computer.
3. Open the extracted folder. Select all its CONTENTS (not the enclosing ZIP).
4. Upload those contents to the ROOT of the GitHub repository and commit to
   the main branch. Confirm render.yaml is visible on the repository's first
   page beside Dockerfile. If it is inside another folder, Render will not
   find it when scanning the repository root.
5. In Render choose New + > Blueprint.
6. Connect the correct GitHub account and select the repository you just made.
7. Render should detect render.yaml and show the smart-study-planner service.
8. Click Apply / Deploy. Wait for the Docker build and deployment to finish.
9. Open the public https://...onrender.com URL shown on the Render service page.

If Render says "render.yaml not found on main branch":
- Open the exact GitHub repository selected in Render.
- Switch to the main branch.
- Confirm render.yaml is visible at the repository ROOT (not inside a folder).
- Confirm the file is committed/pushed to main, then refresh Render and retry.
- If the repository uses another default branch, either set its default branch
  to main or configure the Blueprint to use the branch containing render.yaml.

FEATURES
- Add, complete and delete study tasks.
- Set subject, due date and priority for each task.
- Add and delete exam schedule entries, dates and venues.
- Dashboard counters and completion percentage.
- Subject-wise progress calculated from tasks.
- 25-minute Pomodoro focus timer.
- Quick revision notes.
- Responsive layout for laptop and mobile browsers.

TECHNOLOGY
- Java 17 backend using the JDK built-in HttpServer.
- HTML, CSS and JavaScript frontend.
- Text-file storage in data/; no database installation required.
- Docker deployment configuration for Render.

JAVA OOP EXPLANATION
- Task and Exam are Java classes (blueprints).
- Each task/exam entered creates an object.
- Constructors initialize object fields.
- Methods such as json(), readTasks(), saveTasks(), readExams() and saveExams()
  perform application operations.
- ArrayList stores multiple Task and Exam objects.

HOSTING / DATA NOTE
This is a student demonstration project, not a production multi-user system.
The app stores records in local text files. Render's free service filesystem may
be temporary, so records can be lost when the service restarts or is redeployed.
For persistent data, connect a managed database or supported persistent disk.
No GitHub or Render account is connected here, so this ZIP can be prepared but
an actual public deployment must be completed from your own accounts.
