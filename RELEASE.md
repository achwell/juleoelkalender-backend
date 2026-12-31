# Backend release

Every push to `main` starts a release. You can also start one manually under
**Actions > Release backend > Run workflow**, with `main` selected. The workflow
requires permission to push commits and tags to `main`; branch protection or
repository Actions settings may need to permit this.

The workflow releases the current `MAJOR.MINOR.PATCH-SNAPSHOT` version from
`pom.xml`. It commits and tags the non-SNAPSHOT version as
`version/MAJOR.MINOR.PATCH`, builds and verifies that commit, advances `main`
to the next patch SNAPSHOT, and attaches the release JAR to a GitHub release.
Changes pushed by `GITHUB_TOKEN` do not normally start other push-triggered
workflows, including this release workflow.

Download the JAR from the GitHub release and deploy it manually to the server.
The workflow does not modify the server.

## Production configuration

The local `prod-secrets.properties` file is Git-ignored and contains the JWT
signing key and placeholders for the required database and mail settings.
Replace the placeholders before deploying it to the server, keep it readable
only by the application account, and back it up securely. Do not copy it into
the JAR or commit it. The generated key is unique to this installation; changing
an existing installation's key invalidates its previously issued JWTs.

Start the application with the external file (use an absolute path on the
server):

```sh
java -jar juleoelkalender-backend.jar \
  --spring.config.additional-location=file:/path/to/prod-secrets.properties
```

The file includes optional CORS, frontend URL and SMTP port settings. The
production profile enables SMTP authentication and STARTTLS; use an SMTP
server that supports both. Database credentials must have the permissions
needed for Flyway migrations.

After a release, pull the workflow's version commits before pushing further
changes. If `main` advances while a release is building, its atomic push will
fail rather than overwrite newer commits; the newer push starts its own run.

If publication fails after the commits and tag are pushed, create the GitHub
release manually from the existing tag and attach a JAR built from that tag.
Do not rerun the workflow to recover that release: `main` has already advanced
to the next version. If an atomic push fails, nothing is pushed; resolve the
reported issue and rerun the workflow.
