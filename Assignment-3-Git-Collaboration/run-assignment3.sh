#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TEMPLATE_DIR="$SCRIPT_DIR/student-record-app"
SANDBOX="$(mktemp -d)"

cleanup() {
  cd "$SCRIPT_DIR"
  rm -rf "$SANDBOX"
}
trap cleanup EXIT

REMOTE_REPO="$SANDBOX/origin-remote.git"
REPO_DIR="$SANDBOX/student-record-app"
COLLAB_DIR="$SANDBOX/collaborator-clone"

git init --bare -b main "$REMOTE_REPO" >/dev/null

echo "=== Task 1: Create Git Repository & Initial README ==="
git init -b main "$REPO_DIR"
cd "$REPO_DIR"
git config user.name "HCL Student"
git config user.email "student@hcl-training.local"
git config core.autocrlf false

cp "$TEMPLATE_DIR/pom.xml" pom.xml
cat > README.md <<'EOF'
# Student Record Application

A Java/Maven student record management console application created for **Assignment 3 — Git Fundamentals and Collaboration**.
EOF

mkdir -p src/main/java/com/hcl/studentapp
cp "$TEMPLATE_DIR/src/main/java/com/hcl/studentapp/Student.java" src/main/java/com/hcl/studentapp/Student.java
cat > src/main/java/com/hcl/studentapp/StudentRecordApp.java <<'EOF'
package com.hcl.studentapp;

import java.util.List;

public class StudentRecordApp {

    private static final String APP_BANNER = "=== Student Record Application (v1.0) ===";

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student(101, "Aarav Sharma", "CSE", 92),
                new Student(102, "Bhavya Nair", "ECE", 78),
                new Student(103, "Chirag Patel", "IT", 85),
                new Student(104, "Divya Iyer", "CSE", 90),
                new Student(105, "Eshan Verma", "MECH", 64)
        );

        System.out.println(APP_BANNER);
        System.out.println("Total Enrolled Students: " + students.size());
        students.forEach(s -> System.out.printf("  ID: %d | %-14s | %-4s | Marks: %d%n",
                s.id(), s.name(), s.department(), s.marks()));
    }
}
EOF

git add README.md pom.xml src/
git commit -m "Initialize student record application with README"

echo ""
echo "=== Task 4: Prepare Java/Maven .gitignore & Verify Ignored Files ==="
cp "$TEMPLATE_DIR/.gitignore" .gitignore
mkdir -p target .idea
echo "jar-bytes" > target/student-record-app-1.1.0.jar
echo "<workspace/>" > .idea/workspace.xml
echo "debug log" > app.log

echo "git status --short (target/, .idea/, *.log are ignored):"
git status --short
git add .gitignore
git commit -m "Add Java/Maven .gitignore"

echo ""
echo "=== Task 2: Feature Branch, Implementation, Commit & Merge ==="
git switch -c feature/honors-filter
cat > src/main/java/com/hcl/studentapp/StudentRecordApp.java <<'EOF'
package com.hcl.studentapp;

import java.util.List;
import java.util.Optional;

public class StudentRecordApp {

    private static final String APP_BANNER = "=== Student Record Application (v1.0) ===";
    private static final int HONORS_THRESHOLD = 80;

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student(101, "Aarav Sharma", "CSE", 92),
                new Student(102, "Bhavya Nair", "ECE", 78),
                new Student(103, "Chirag Patel", "IT", 85),
                new Student(104, "Divya Iyer", "CSE", 90),
                new Student(105, "Eshan Verma", "MECH", 64)
        );

        System.out.println(APP_BANNER);
        System.out.println("Total Enrolled Students: " + students.size());
        students.forEach(s -> System.out.printf("  ID: %d | %-14s | %-4s | Marks: %d%n",
                s.id(), s.name(), s.department(), s.marks()));

        System.out.println("\n--- Honors Roster (Marks >= " + HONORS_THRESHOLD + ") ---");
        students.stream()
                .filter(s -> s.marks() >= HONORS_THRESHOLD)
                .forEach(s -> System.out.printf("  * %s (%s) - %d%n", s.name(), s.department(), s.marks()));

        System.out.println("\n--- Student Lookup (ID 103) ---");
        Optional<Student> match = findById(students, 103);
        System.out.println(match.map(Student::toString).orElse("Student not found"));
    }

    public static Optional<Student> findById(List<Student> students, int id) {
        return students.stream()
                .filter(student -> student.id() == id)
                .findFirst();
    }
}
EOF

git add src/main/java/com/hcl/studentapp/StudentRecordApp.java
git commit -m "Add honors roster filter and ID lookup feature"

git switch main
git merge --no-ff feature/honors-filter -m "Merge feature/honors-filter into main"

echo ""
echo "=== Task 3: Deliberate Merge Conflict & Resolution ==="
git switch -c branch-alpha
sed -i 's/v1.0/v1.1 - Release Edition/' src/main/java/com/hcl/studentapp/StudentRecordApp.java
git add src/main/java/com/hcl/studentapp/StudentRecordApp.java
git commit -m "Update banner to Release Edition on branch-alpha"

git switch main
git switch -c branch-beta
sed -i 's/v1.0/v1.1 - Honors Edition/' src/main/java/com/hcl/studentapp/StudentRecordApp.java
git add src/main/java/com/hcl/studentapp/StudentRecordApp.java
git commit -m "Update banner to Honors Edition on branch-beta"

git switch main
git merge --no-ff branch-alpha -m "Merge branch-alpha into main"

echo "Merging branch-beta into main (expecting conflict on APP_BANNER):"
git merge branch-beta || true

echo ""
echo "Conflict markers in StudentRecordApp.java:"
sed -n '5,15p' src/main/java/com/hcl/studentapp/StudentRecordApp.java

echo ""
echo "Resolving conflict to unified banner..."
cp "$TEMPLATE_DIR/src/main/java/com/hcl/studentapp/StudentRecordApp.java" src/main/java/com/hcl/studentapp/StudentRecordApp.java
git add src/main/java/com/hcl/studentapp/StudentRecordApp.java
git commit -m "Resolve merge conflict between branch-alpha and branch-beta"

echo ""
echo "=== Task 5: Connect Remote, Push & Pull Operations ==="
git remote add origin "$REMOTE_REPO"
git remote -v
git push -u origin main

git clone "$REMOTE_REPO" "$COLLAB_DIR"
cd "$COLLAB_DIR"
git config user.name "HCL Teammate"
git config user.email "teammate@hcl-training.local"
git config core.autocrlf false
cp "$TEMPLATE_DIR/README.md" README.md
git add README.md
git commit -m "Add Features, Build & Contributing guide to README"
git push origin main

cd "$REPO_DIR"
echo "Pulling teammate's remote changes into local main:"
git pull origin main

echo ""
echo "=== Verification: Compile & Run Resolved Student Record App ==="
mkdir -p target/classes
javac -d target/classes src/main/java/com/hcl/studentapp/*.java
java -cp target/classes com.hcl.studentapp.StudentRecordApp

echo ""
echo "=== Commit History (git log --oneline --graph --decorate --all) ==="
git log --oneline --graph --decorate --all
