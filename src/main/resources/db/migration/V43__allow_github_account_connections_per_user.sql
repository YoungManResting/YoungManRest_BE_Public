-- A GitHub App installation is the actual authorization boundary. The same
-- GitHub account can install the App independently while using separate local
-- YoungManRest accounts, so only user_id and installation_id must be unique.
DROP INDEX IF EXISTS uk_github_connection_github_user_active;
