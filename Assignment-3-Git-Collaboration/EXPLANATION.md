# Assignment 3 — Git Workflow & Merge Conflict Resolution Documentation

This document explains the Git workflow, `.gitignore` setup, deliberate merge conflict resolution, and remote collaboration steps demonstrated in **Assignment 3**.

---

## 1. Repository & Feature Branch Workflow

1. **Repository Initialization**:
   - `git init -b main student-record-app` initialized the repository on `main` with `README.md`, `pom.xml`, `Student.java`, and the base `StudentRecordApp.java` (`v1.0`).
2. **Feature Branch (`feature/honors-filter`)**:
   - `git switch -c feature/honors-filter` created an isolated branch for adding the honors roster (`marks >= 80`) and `findById` lookup.
   - Changes were staged (`git add`), committed (`90dcf57`), and merged into `main` with `git merge --no-ff feature/honors-filter` (`ed10e5f`) to preserve branch history in the commit graph.

---

## 2. Deliberate Merge Conflict & How It Was Resolved

To create a real conflict, two branches diverged from `main` and modified the **same line** (`APP_BANNER` in `StudentRecordApp.java`):

- **`branch-alpha`**: Changed `APP_BANNER` to `"=== Student Record Application (v1.1 - Release Edition) ==="`.
- **`branch-beta`**: Changed `APP_BANNER` to `"=== Student Record Application (v1.1 - Honors Edition) ==="`.

After merging `branch-alpha` into `main`, merging `branch-beta` failed automatically with:

```text
Auto-merging src/main/java/com/hcl/studentapp/StudentRecordApp.java
CONFLICT (content): Merge conflict in src/main/java/com/hcl/studentapp/StudentRecordApp.java
Automatic merge failed; fix conflicts and then commit the result.
```

Inspecting the file showed Git's conflict markers:

```java
<<<<<<< HEAD
    private static final String APP_BANNER = "=== Student Record Application (v1.1 - Release Edition) ===";
=======
    private static final String APP_BANNER = "=== Student Record Application (v1.1 - Honors Edition) ===";
>>>>>>> branch-beta
```

### Resolution Steps
1. **Inspected both changes**: Kept the release version (`v1.1`) from `HEAD` (`branch-alpha`) and the honors label from `branch-beta`.
2. **Edited the file**: Replaced the conflict block with `"=== Student Record Application (v1.1 - Release & Honors Edition) ==="` and removed all `<<<<<<<`, `=======`, and `>>>>>>>` markers.
3. **Verified**: Compiled and ran `StudentRecordApp` with `javac`/`java` to confirm valid syntax and output.
4. **Staged & committed**: Executed `git add src/main/java/com/hcl/studentapp/StudentRecordApp.java` followed by `git commit -m "Resolve merge conflict between branch-alpha and branch-beta"` (`9c82b6d`).

---

## 3. Java/Maven `.gitignore`

[student-record-app/.gitignore](student-record-app/.gitignore) prevents non-source artifacts from entering version control:
- **Build outputs**: `target/`, `*.class`, `*.jar`, `*.war`, `*.ear`, Maven release plugin artifacts (`pom.xml.tag`, `release.properties`), and `.mvn/wrapper/maven-wrapper.jar`.
- **IDE & OS metadata**: `.idea/`, `*.iml`, `.vscode/`, `.settings/`, `.classpath`, `.project`, `.DS_Store`, `Thumbs.db`.
- **Logs & secrets**: `*.log`, `hs_err_pid*`, `.env`, `*.local`.

Creating dummy `target/student-record-app-1.1.0.jar`, `.idea/workspace.xml`, and `app.log` files and running `git status --short` confirmed none of them appeared as untracked files.

---

## 4. Remote `push` & `pull` Operations

1. **Connect & Push**: `git remote add origin <remote-url>` followed by `git push -u origin main` published `main` and set the upstream tracking branch.
2. **Collaborator Change & Pull**: A second clone (`collaborator-clone`) committed an updated `README.md` (`7c7b2bf`) and pushed to `origin main`. Running `git pull origin main` in the primary repository fetched and fast-forwarded `main` cleanly (`9c82b6d..7c7b2bf`).
