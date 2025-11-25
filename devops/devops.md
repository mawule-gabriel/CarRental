# DevOps Setup and Usage Guide

## Pre-commit Hooks Setup

### Initial Setup
Before using the pre-commit hooks, you need to initialize them:

1. Navigate to the service directory:
   ```bash
   cd services/<service_directory>
   ```

2. Make the initialization script executable:
   ```bash
   chmod +x .github/init-hook.sh
   ```

3. Run the initialization script:
   ```bash
   .github/init-hook.sh
   ```

This script uses the `git-build-hook` Maven plugin to:
- Configure Git hooks automatically
- Mount the user's `.git/hooks` directory
- Set up pre-commit hooks with Maven integration
- Ensure hooks are executable

### Troubleshooting Hook Setup
If hooks aren't working as expected:
```bash
# Reset Git hooks configuration
git config --unset core.hooksPath

# Verify hooks path
git config --get core.hooksPath

# Reconfigure hooks
mvn git-build-hook:configure
```

### Pre-commit Hook Features

The pre-commit hook performs the following checks before each commit:

1. **Checkstyle Validation**
   - Runs `mvn checkstyle:check`
   - Enforces Google Java Style Guide
   - Checks for code style violations
   - Fails if any style violations are found

   Example violation:
   ```java
   // Bad
   public class BadClass{  // Missing space before {
       private int BadVariable;  // Should be camelCase
   }

   // Good
   public class GoodClass {
       private int goodVariable;
   }
   ```

2. **Maven Tests**
   - Runs `mvn test`
   - Executes all unit tests
   - Fails if any tests fail

   Example test failure:
   ```java
   @Test
   public void testCalculation() {
       Calculator calc = new Calculator();
       assertEquals(4, calc.add(2, 2));  // Will fail if implementation is wrong
   }
   ```


## Checkstyle Configuration

### Overview
The project uses Google's Java Style Guide with some customizations. The configuration is in `google_checks.xml`.

### Key Features
- UTF-8 encoding
- 100-character line length limit
- Strict naming conventions
- Import order rules
- Code block rules
- Magic number checks

### Common Violations and Fixes

1. **Import Violations**
   ```java
   // Bad
   import java.util.*;  // Star import

   // Good
   import java.util.List;
   import java.util.ArrayList;
   ```

2. **Naming Conventions**
   ```java
   // Bad
   public class bad_class_name {  // Should be PascalCase
       private int BAD_VARIABLE;  // Should be camelCase
   }

   // Good
   public class GoodClassName {
       private int goodVariable;
   }
   ```

3. **Whitespace Issues**
   ```java
   // Bad
   if(condition){  // Missing spaces
       doSomething();
   }

   // Good
   if (condition) {
       doSomething();
   }
   ```


### Running Checkstyle Manually
```bash


# Generate checkstyle report
mvn checkstyle:checkstyle


```

## Maven Configuration

### Plugins
1. **Maven Checkstyle Plugin**
   ```xml
   <plugin>
       <groupId>org.apache.maven.plugins</groupId>
       <artifactId>maven-checkstyle-plugin</artifactId>
       <version>3.3.1</version>
       <configuration>
           <configLocation>${project.basedir}/google_checks.xml</configLocation>
           <encoding>UTF-8</encoding>
           <consoleOutput>true</consoleOutput>
           <failsOnError>true</failsOnError>
       </configuration>
   </plugin>
   ```



2. **Git Build Hook Plugin**
   ```xml
   <plugin>
       <groupId>com.rudikershaw.gitbuildhook</groupId>
       <artifactId>git-build-hook-maven-plugin</artifactId>
       <version>4.0.0</version>
       <configuration>
           <gitConfig>
               <core.hooksPath>${project.basedir}/.github/hooks</core.hooksPath>
           </gitConfig>
       </configuration>
   </plugin>
   ```


## Best Practices



1. **Code Style**
   - Follow Google Java Style Guide
   - Use meaningful variable names
   - Add proper JavaDoc comments

3. **Testing**
   - Write unit tests for new features
   - Run tests before committing
   - Fix failing tests immediately
   - Aim for high test coverage



### Getting Help
- Check the [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- Review [Checkstyle documentation](https://checkstyle.org/)
- Consult the Maven documentation for plugin details
- Check [Git Build Hook Plugin documentation](https://github.com/rudikershaw/git-build-hook)

## Service Pipeline Documentation

### Overview
The service pipeline (`service-pipeline.yml`) is a comprehensive CI/CD workflow designed for our microservices architecture. It ensures code quality, security, and proper testing across all services while optimizing resource usage through matrix strategy.

### Pipeline Stages

1. **Branch Validation**
   - Enforces branch naming conventions
   - Validates format: `type/description`
   - Supported types: feature, bugfix, hotfix, release
   - Example: `feature/user-authentication`

2. **Commit Message Validation**
   - Enforces Conventional Commits format
   - Format: `type(scope): description`
   - Supported types: feat, fix, chore, docs, style, refactor, test, perf, ci, build, revert
   - Example: `feat(auth): add login functionality`

3. **Change Detection**
   - Identifies which services have been modified
   - Only triggers pipeline for affected services
   - Creates a matrix of changed services for parallel processing

4. **Security Scanning (Trivy)**
   - Performs vulnerability scanning on changed services
   - Different severity levels for main vs other branches:
     - Main: CRITICAL, HIGH
     - Others: CRITICAL, HIGH, MEDIUM
   - Scans for:
     - OS vulnerabilities
     - Library vulnerabilities
     - Configuration issues
     - Secrets (non-main branches)

5. **Build and Test**
   - Runs for each changed service
   - Performs sensitive data checks
   - Runs Checkstyle validation
   - Compiles the service
   - Executes unit tests
   - Uploads test results as artifacts

### Matrix Strategy Benefits

The pipeline uses GitHub Actions' matrix strategy for several key benefits:

1. **Resource Optimization**
   - Only processes services that have changed
   - Avoids unnecessary builds and tests
   - Reduces GitHub Actions minutes usage

2. **Parallel Processing**
   - Each service runs in parallel
   - Faster overall pipeline execution
   - Independent service processing

3. **Isolated Testing**
   - Each service's tests run independently
   - Failures in one service don't affect others
   - Clearer error reporting per service

4. **Scalability**
   - Easy to add new services
   - No pipeline modification needed
   - Automatic inclusion in matrix

### Matrix Implementation
```yaml
strategy:
  matrix:
    service: ${{ fromJson(needs.detect-changes.outputs.matrix).service }}
```
- Dynamically creates jobs based on changed services
- Each service gets its own isolated environment
- Parallel execution of identical steps

### Security Considerations

1. **Branch Protection**
   - Main branch requires all checks to pass
   - No direct pushes to main
   - Pull request reviews required

2. **Sensitive Data Protection**
   - Scans for hardcoded credentials
   - Excludes legitimate patterns (e.g., `@Value`, `System.getenv`)
   - Different security levels for main vs development

3. **Artifact Management**
   - Test results retained for 7 days
   - Security scan results in GitHub Security tab
   - Clear categorization by service

### Best Practices

1. **Branch Management**
   - Use feature branches for development
   - Follow naming conventions
   - Keep branches up to date

2. **Commit Messages**
   - Use conventional commits
   - Be descriptive and clear
   - Include scope when relevant

3. **Service Development**
   - Keep services independent
   - Maintain clear boundaries
   - Follow consistent patterns

### Troubleshooting

1. **Pipeline Failures**
   - Check service-specific logs
   - Review test results
   - Verify security scan findings

2. **Matrix Issues**
   - Verify service detection
   - Check matrix output format
   - Ensure proper JSON formatting

3. **Security Scan Problems**
   - Review Trivy installation
   - Check scan configuration
   - Verify SARIF output

### Getting Help
- Review [GitHub Actions Matrix Strategy](https://docs.github.com/en/actions/using-jobs/using-a-matrix-for-your-jobs)
- Check [Trivy Documentation](https://aquasecurity.github.io/trivy/)
- Consult [GitHub Security Features](https://docs.github.com/en/code-security) 


<!-- SONAR DOCS -->


### SonarQube Configuration
Each service has its own SonarQube configuration:

1. **Project Properties**
   - Located in `sonar-project.properties`
   - Service-specific project keys and names
   - Coverage and source code settings

2. **Maven Configuration**
   - SonarQube Maven plugin (v3.10.0.2594)
   - JaCoCo Maven plugin (v0.8.11)
   - Proper plugin executions for analysis and coverage

3. **Running SonarQube Analysis**
   To run SonarQube analysis locally:
   ```bash
   mvn clean verify sonar:sonar \
     -Dsonar.host.url=<PROJECT_SONAR_URL>\
     -Dsonar.login=<SONAR_TOKEN>
   ```

4. **Quality Gates**
   - Default quality gates initially
   - Custom gates to be configured in future updates



    