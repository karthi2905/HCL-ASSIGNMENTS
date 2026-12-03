# Assignment 3 — Git Fundamentals and Collaboration

Hands-on Git collaboration assignment built around a Java/Maven **Student Record Application**, demonstrating repository initialization, feature branching and merging, deliberate merge conflict creation and resolution, a Java/Maven `.gitignore`, and remote `push`/`pull` operations.

## Repository URL

- **GitHub Repository**: https://github.com/karthi2905/HCL-ASSIGNMENTS

## Requirements Covered

1. **Git Repository & `README.md`**: Initialized `student-record-app` on `main` with `README.md`, `pom.xml`, and `Student` / `StudentRecordApp` Java sources.
2. **Feature Branch, Commit & Merge**: Created `feature/honors-filter`, implemented the honors roster (`marks >= 80`) and `findById` lookup using `Optional<Student>`, committed, and merged into `main`.
3. **Deliberate Merge Conflict & Resolution**: Created two diverging branches (`branch-alpha` and `branch-beta`) that both modified the `APP_BANNER` line in `StudentRecordApp.java`, merged `branch-alpha`, triggered a `CONFLICT (content)` on `branch-beta`, resolved the conflict markers into a unified banner, verified compilation/execution, and committed the merge resolution.
4. **Java/Maven `.gitignore`**: Configured [student-record-app/.gitignore](student-record-app/.gitignore) to exclude `target/`, compiled `*.class`/`*.jar` binaries, Maven release artifacts, `.idea/`/`.vscode/` IDE files, logs, `.env`, and OS files.
5. **Remote `push` & `pull`**: Connected to an `origin` remote, pushed `main` (`git push -u origin main`), simulated a collaborator commit pushed from a second clone, and pulled the remote update back into local `main` (`git pull origin main`).

## Files

- [student-record-app/](student-record-app) — Java 21 / Maven student record application (`pom.xml`, `.gitignore`, `README.md`, `Student.java`, `StudentRecordApp.java`)
- [run-assignment3.ps1](run-assignment3.ps1) — PowerShell script reproducing tasks 1–5 end-to-end in a clean sandbox
- [run-assignment3.sh](run-assignment3.sh) — Bash script reproducing tasks 1–5 end-to-end
- [EXPLANATION.md](EXPLANATION.md) — documentation of the branching workflow, deliberate merge conflict resolution, `.gitignore`, and remote `push`/`pull`
- [sample-output.txt](sample-output.txt) — captured terminal output including `git status`, conflict markers, `push`/`pull`, app run, and `git log --oneline --graph --decorate --all`

## How to Run

Reproduce the full Git workflow on Windows (PowerShell):

```powershell
cd Assignment-3-Git-Collaboration
powershell -ExecutionPolicy Bypass -File .\run-assignment3.ps1
```

Or run the Student Record Application directly with Maven:

```bash
cd Assignment-3-Git-Collaboration/student-record-app
mvn compile exec:java
```
