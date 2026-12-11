# GitHub Collaboration Workflow

1. Create a repository with a clear project name.
2. Keep `.env` and credentials out of Git. Confirm `.gitignore` is active.
3. Commit small, meaningful changes.
4. Open Issues for tasks and bugs.
5. Use feature branches such as `feature/patient-search`.
6. Push branches and open Pull Requests.
7. Review changes before merging to `main`.
8. Invite the lecturer as a collaborator using their GitHub account identifier.
9. Include README setup instructions and the MIT licence.
10. Before submission, verify the repository URL, lecturer access, source tree, SQL file, report and real screenshots.

Example:
```bash
git checkout -b feature/doctor-management
git add src/
git commit -m "feat: add doctor registration"
git push -u origin feature/doctor-management
```
