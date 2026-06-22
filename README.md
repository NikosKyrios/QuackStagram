**Quackstagram — University Project**

- **Purpose:** A university assignment implementing the database layer for a small social app inspired by Instagram (Quackstagram).
- **Scope:** The provided repository contains UI and model classes that were supplied as starter code. For this project we implemented the database-related components and import logic that build and populate the local test database from the included text files in `data/`.

**What We Implemented**
- **Database layer:** Code in `src/database` (connection helpers and import logic) and related glue to persist and query application data.
- **Data import:** The plain text files in `data/` were used to create and populate the application's test database (users, posts, relationships, notifications).

**What Was Provided**
- **Model and UI:** The `src/model` and `src/UI` classes were provided by course staff/instructors. We did not author those files; we integrated our database work with them.

**Contributors**
- Student: (project author)
- Collaborator: `ToastedMusCactus` (visible in the repository history)

Do not claim sole authorship of the UI/model code — the database/import work in `src/database` and any scripts we added are our contribution.

**Running the project**
- The application entry point is the `SignInUI` class (in `src/UI`). Launch it from your IDE by running the `SignInUI` main class.
- You can also compile from the command line (example):

```bash
javac -d out $(find src -name "*.java")
java -cp out UI.SignInUI
```

Adjust the package/classpath based on your environment or IDE — some IDEs will handle compilation and run configuration automatically.

**Security / data note**
- The `data/` folder contains sample/test data. Any passwords or credentials in those files are example/test values and should not be treated as secure.

**License & housekeeping**
- This repository is licensed under the MIT License. See the `LICENSE` file.
- A `.gitignore` has been added to exclude compiled `.class` files and common build/IDE artifacts. Tracked compiled files were removed from the index where possible; please run the cleanup commands below locally if needed.

To remove compiled classes from git tracking (run locally):

```bash
git rm --cached -r "*.class" out/ || true
git commit -m "Remove compiled class files and add .gitignore"
```

If you need help cleaning history to purge binaries, consider `git filter-repo` or the BFG repo-cleaner (use with care).