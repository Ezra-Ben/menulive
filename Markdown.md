Android Project Collaboration Guide

This document defines how our team collaborates using GitHub. 
Follow these rules to keep the project clean, organized, and conflict-free.


Branching Strategy

We use a simple structured workflow:

* `main` → Stable, production-ready code
* `dev` → Integration and testing branch
* `feature/*` → Individual feature branches


Workflow Overview

1. Create or pick an Issue in Github Project `menulive`
2. Create a feature branch from `dev`
3. Implement your feature
4. Push your branch to Github
5. Open a Pull Request (PR) → into `dev`
6. Code review + testing
7. Merge into `dev`
8. Periodically merge `dev` → `main` (release)



Step-by-Step Guide

### 1. Sync your local repo

```
git checkout dev
git pull origin dev
```

---

### 2. Create a feature branch

```
git checkout -b feature/<feature-name>
```

Example:

```
git checkout -b feature/login-screen
```


### 3. Work on your feature

* Keep changes focused (one feature per branch)
* Commit regularly with meaningful messages



### 4. Push your branch

```
git push origin feature/<feature-name>
```


### 5. Open a Pull Request (PR)

* Target branch: `dev`
* Add description of what you did
* Link related issue (if any)

Example:

```
Fixes #12
```



### 6. Review & Merge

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
