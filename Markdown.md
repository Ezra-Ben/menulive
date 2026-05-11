Android Project Collaboration Guide

This document defines how our team collaborates using GitHub. 
Follow these rules to keep the project clean, organized, and conflict-free.


Branching Strategy

We use a simple structured workflow:

* `main` → Stable, production-ready release code
* `dev` → Integration and testing branch(all tested features merge here)
* `feature/*` → Individual feature development branches


## Workflow Overview

1. Create or pick an Issue in Github Project `menulive`
2. Create a feature branch from `dev`
3. Implement your feature
4. Push your branch to Github
5. Open a Pull Request (PR) → into `dev` not `main`
6. Code review + testing
7. Merge into `dev`
8. Periodically merge `dev` → `main` (release)


# IMPORTANT CONCEPT (READ FIRST)

## If your Android project exists locally but is not committed:
- Git does NOT recognize it as part of history
- Switching branches may make files “disappear” from view
- Nothing is deleted — files are simply not part of Git tracking



Step-by-Step Guide

## Initial Setup (For Teammates WITH Existing Local Projects)

### Step 1. Initialize Git(if not initialized already)
Inside your local project root:

```
git init
```

### Step 2: Save current work as first commit (VERY IMPORTANT)
This protects existing code before connecting to GitHub.

```
git add .
git commit -m "Initial local project snapshot"
```


### Step3: Connect to the main repository

```
git remote add origin https://github.com/Ezra-Ben/menulive.git
```
Verify:
```
git remote -v
```

### Step 4: Fetch remote branches
```
git fetch origin
```

### Step 5: Create local dev branch to aligm with shared dev from GitHub
```
git checkout -b dev origin/dev
```

## NORMAL DEVELOPMENT WORKFLOW (DAILY USAGE)
After setup, ALL work follows this cycle:

### Step 1: Sync latest changes
```
git checkout dev
git pull origin dev
```

### Step 2: Create feature branch
```
git checkout -b feature/<feature-name>
```

### Step 3: Develop feature
Make code changes normally.

### Step 4: Commit work
```
git add .
git commit -m "Describe feature clearly"
```

### Step 5: Push feature branch
```
git push origin feature/<feature-name>
```

======================+++++++++++++++++++++=======================+++++++++++++++++++

### Create a Pull Request (PR)
* Target branch: `dev`
* Add description of what you did
* Link related issue (if any)

Example:

```
Fixes #12
```


### Review & Merge

* PR will be reviewed
* Fix requested changes if needed
* Once approved → merged into `dev`



## Testing Process

* All features are tested in `dev`
* Ensure:

  * App builds successfully
  * No crashes
  * Feature works as expected



## Releasing

When `dev` is stable:

```
dev → main
```

This marks a release version of the app.


## Project Management

We use GitHub tools to organize work:

### Issues

* Each task = one Issue
* Assign yourself before working
* Add clear descriptions

### Project Board

* Track progress using:

  * To Do
  * In Progress
  * Done


## Rules & Best Practices

### Do NOT:

* Push directly to `main`
* Push directly to `dev` (without PR)
* Mix multiple features in one branch

### Always:

* Pull latest changes before starting
* Use clear branch names
* Write meaningful commit messages
* Keep PRs small and focused



## Naming Conventions

Branches:

```
feature/<name>
bugfix/<name>
```

Examples:

```
feature/signup-flow
bugfix/crash-on-launch
```


## Key Concept

* `feature/*` → where you build
* `dev` → where we integrate
* `main` → final product


## Final Note

Consistency is more important than complexity.
Follow this guide strictly to avoid conflicts and confusion.
