#!/bin/sh

set -e
# fail on error 

# Ensure Maven is installed
command -v mvn >/dev/null 2>&1 || {
  echo "Maven is not installed. Aborting." >&2
  exit 1
}

# Ensure Java is installed
command -v java >/dev/null 2>&1 || {
  echo "Java is not installed. Aborting." >&2
  exit 1
}

# Ensure Git is installed
command -v git >/dev/null 2>&1 || {
  echo "Git is not installed. Aborting." >&2
  exit 1
}

# Inform user
echo "Setting up development environment..."

# Install Maven dependencies first
echo "Installing Maven dependencies..."
mvn clean install -DskipTests

# Verify Maven dependencies
if [ ! -d "target" ]; then
  echo "Failed to install Maven dependencies. Aborting." >&2
  exit 1
fi

# Inform user
echo "Mounting custom Git hooks as defined in pom.xml..."

# Run the Maven plugin to configure Git hooks
echo "Configuring Git hooks..."
mvn git-build-hook:configure

# Verify hook installation
if [ ! -f ".github/hooks/pre-commit" ]; then
  echo "Failed to install Git hooks. Aborting." >&2
  exit 1
fi

# Verify hooks path is set correctly
HOOKS_PATH=$(git config --get core.hooksPath)
if [ -z "$HOOKS_PATH" ]; then
  echo "Git hooks path not set. Aborting." >&2
  exit 1
fi

echo "Git hooks path set to: $HOOKS_PATH"
echo "Development environment setup completed successfully."
echo "You can now start committing changes. The pre-commit hooks will ensure code quality."