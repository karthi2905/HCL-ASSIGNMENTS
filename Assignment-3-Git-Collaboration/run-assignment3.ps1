$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$templateDir = Join-Path $scriptDir "student-record-app"
$sandbox = Join-Path ([System.IO.Path]::GetTempPath()) "hcl-assignment3-git-collab"

if (Test-Path $sandbox) {
    Remove-Item -Recurse -Force $sandbox
}
New-Item -ItemType Directory -Path $sandbox | Out-Null

$utf8NoBom = [System.Text.UTF8Encoding]::new($false)

try {
    $remoteRepo = Join-Path $sandbox "origin-remote.git"
    $repoDir = Join-Path $sandbox "student-record-app"
    $collabDir = Join-Path $sandbox "collaborator-clone"

    git init --bare -b main $remoteRepo | Out-Null

    Write-Output "=== Task 1: Create Git Repository & Initial README ==="
    git init -b main $repoDir
    Set-Location $repoDir
    git config user.name "HCL Student"
    git config user.email "student@hcl-training.local"
    git config core.autocrlf false

    Copy-Item (Join-Path $templateDir "pom.xml") (Join-Path $repoDir "pom.xml")

    $initialReadme = @"
# Student Record Application

A Java/Maven student record management console application created for **Assignment 3 — Git Fundamentals and Collaboration**.
"@ + "`n"
    [System.IO.File]::WriteAllText((Join-Path $repoDir "README.md"), $initialReadme, $utf8NoBom)

    $javaPkgDir = Join-Path $repoDir "src\main\java\com\hcl\studentapp"
    New-Item -ItemType Directory -Path $javaPkgDir -Force | Out-Null
    Copy-Item (Join-Path $templateDir "src\main\java\com\hcl\studentapp\Student.java") (Join-Path $javaPkgDir "Student.java")

    $baseApp = @'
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
'@ + "`n"
    [System.IO.File]::WriteAllText((Join-Path $javaPkgDir "StudentRecordApp.java"), $baseApp, $utf8NoBom)

    git add README.md pom.xml src/
    git commit -m "Initialize student record application with README"

    Write-Output ""
    Write-Output "=== Task 4: Prepare Java/Maven .gitignore & Verify Ignored Files ==="
    Copy-Item (Join-Path $templateDir ".gitignore") (Join-Path $repoDir ".gitignore")
    New-Item -ItemType Directory -Path (Join-Path $repoDir "target"), (Join-Path $repoDir ".idea") -Force | Out-Null
    [System.IO.File]::WriteAllText((Join-Path $repoDir "target\student-record-app-1.1.0.jar"), "jar-bytes", $utf8NoBom)
    [System.IO.File]::WriteAllText((Join-Path $repoDir ".idea\workspace.xml"), "<workspace/>", $utf8NoBom)
    [System.IO.File]::WriteAllText((Join-Path $repoDir "app.log"), "debug log", $utf8NoBom)

    Write-Output "git status --short (target/, .idea/, *.log are ignored):"
    git status --short
    git add .gitignore
    git commit -m "Add Java/Maven .gitignore"

    Write-Output ""
    Write-Output "=== Task 2: Feature Branch, Implementation, Commit & Merge ==="
    git switch -c feature/honors-filter

    $featureApp = @'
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
'@ + "`n"
    [System.IO.File]::WriteAllText((Join-Path $javaPkgDir "StudentRecordApp.java"), $featureApp, $utf8NoBom)

    git add src/main/java/com/hcl/studentapp/StudentRecordApp.java
    git commit -m "Add honors roster filter and ID lookup feature"

    git switch main
    git merge --no-ff feature/honors-filter -m "Merge feature/honors-filter into main"

    Write-Output ""
    Write-Output "=== Task 3: Deliberate Merge Conflict & Resolution ==="
    git switch -c branch-alpha
    $alphaApp = $featureApp.Replace('=== Student Record Application (v1.0) ===', '=== Student Record Application (v1.1 - Release Edition) ===')
    [System.IO.File]::WriteAllText((Join-Path $javaPkgDir "StudentRecordApp.java"), $alphaApp, $utf8NoBom)
    git add src/main/java/com/hcl/studentapp/StudentRecordApp.java
    git commit -m "Update banner to Release Edition on branch-alpha"

    git switch main
    git switch -c branch-beta
    $betaApp = $featureApp.Replace('=== Student Record Application (v1.0) ===', '=== Student Record Application (v1.1 - Honors Edition) ===')
    [System.IO.File]::WriteAllText((Join-Path $javaPkgDir "StudentRecordApp.java"), $betaApp, $utf8NoBom)
    git add src/main/java/com/hcl/studentapp/StudentRecordApp.java
    git commit -m "Update banner to Honors Edition on branch-beta"

    git switch main
    git merge --no-ff branch-alpha -m "Merge branch-alpha into main"

    Write-Output "Merging branch-beta into main (expecting conflict on APP_BANNER):"
    $ErrorActionPreference = "Continue"
    git merge branch-beta
    $ErrorActionPreference = "Stop"

    Write-Output ""
    Write-Output "Conflict markers in StudentRecordApp.java:"
    Get-Content (Join-Path $javaPkgDir "StudentRecordApp.java") | Select-Object -Index (4..14)

    Write-Output ""
    Write-Output "Resolving conflict to unified banner..."
    Copy-Item (Join-Path $templateDir "src\main\java\com\hcl\studentapp\StudentRecordApp.java") (Join-Path $javaPkgDir "StudentRecordApp.java")
    git add src/main/java/com/hcl/studentapp/StudentRecordApp.java
    git commit -m "Resolve merge conflict between branch-alpha and branch-beta"

    Write-Output ""
    Write-Output "=== Task 5: Connect Remote, Push & Pull Operations ==="
    git remote add origin $remoteRepo
    git remote -v
    git push -u origin main

    # Simulate a teammate pushing a README update to the same remote repository
    git clone $remoteRepo $collabDir
    Set-Location $collabDir
    git config user.name "HCL Teammate"
    git config user.email "teammate@hcl-training.local"
    git config core.autocrlf false
    Copy-Item (Join-Path $templateDir "README.md") (Join-Path $collabDir "README.md")
    git add README.md
    git commit -m "Add Features, Build & Contributing guide to README"
    git push origin main

    # Pull the remote update back into the primary local repository
    Set-Location $repoDir
    Write-Output "Pulling teammate's remote changes into local main:"
    git pull origin main

    Write-Output ""
    Write-Output "=== Verification: Compile & Run Resolved Student Record App ==="
    New-Item -ItemType Directory -Path (Join-Path $repoDir "target\classes") -Force | Out-Null
    javac -d (Join-Path $repoDir "target\classes") (Join-Path $javaPkgDir "Student.java") (Join-Path $javaPkgDir "StudentRecordApp.java")
    java -cp (Join-Path $repoDir "target\classes") com.hcl.studentapp.StudentRecordApp

    Write-Output ""
    Write-Output "=== Commit History (git log --oneline --graph --decorate --all) ==="
    git log --oneline --graph --decorate --all
}
finally {
    Set-Location $scriptDir
    if (Test-Path $sandbox) {
        Remove-Item -Recurse -Force $sandbox
    }
}
