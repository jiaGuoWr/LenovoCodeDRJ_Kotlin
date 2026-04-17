#!/bin/bash
# DRJ Kotlin Analyzer - Quick Test Script
# 快速启动沙盒 IDE 进行测试

echo "==================================="
echo "DRJ Kotlin Analyzer Test Launcher"
echo "==================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if Gradle is available
if [ -f "./gradlew" ]; then
    GRADLE="./gradlew"
elif command -v gradle &> /dev/null; then
    GRADLE="gradle"
else
    echo -e "${RED}Error: Gradle not found${NC}"
    echo "Please install Gradle or run from project root with ./gradlew"
    exit 1
fi

echo "Using Gradle: $GRADLE"
echo ""

# Function to wait for user input
wait_for_key() {
    echo ""
    read -p "Press Enter to continue..."
}

# Menu
echo "Select an option:"
echo ""
echo "1) Build Plugin (./gradlew buildPlugin)"
echo "2) Run Sandbox IDE (./gradlew runIde)"
echo "3) Run Tests (./gradlew test)"
echo "4) Clean Build (./gradlew clean)"
echo "5) Verify Plugin (./gradlew verifyPlugin)"
echo "6) Build and Run All"
echo "0) Exit"
echo ""
read -p "Enter choice [0-6]: " choice

case $choice in
    1)
        echo -e "${YELLOW}Building plugin...${NC}"
        $GRADLE buildPlugin
        echo ""
        echo -e "${GREEN}Build complete! Plugin located at:${NC}"
        ls -lh build/distributions/*.zip 2>/dev/null || echo "Build output not found"
        ;;
    2)
        echo -e "${YELLOW}Starting sandbox IDE...${NC}"
        echo "This will download IntelliJ IDEA Community Edition if not present."
        echo "First run may take several minutes."
        echo ""
        $GRADLE runIde
        ;;
    3)
        echo -e "${YELLOW}Running tests...${NC}"
        $GRADLE test
        echo ""
        echo -e "${GREEN}Test results:${NC}"
        find build/reports/tests -name "*.html" -exec echo "View report: file://{}" \; 2>/dev/null
        ;;
    4)
        echo -e "${YELLOW}Cleaning build...${NC}"
        $GRADLE clean
        echo -e "${GREEN}Clean complete!${NC}"
        ;;
    5)
        echo -e "${YELLOW}Verifying plugin compatibility...${NC}"
        $GRADLE verifyPlugin
        ;;
    6)
        echo -e "${YELLOW}Running full build and test sequence...${NC}"
        echo ""

        echo "Step 1/4: Cleaning..."
        $GRADLE clean || exit 1

        echo ""
        echo "Step 2/4: Running tests..."
        $GRADLE test || exit 1

        echo ""
        echo "Step 3/4: Building plugin..."
        $GRADLE buildPlugin || exit 1

        echo ""
        echo "Step 4/4: Verifying plugin..."
        $GRADLE verifyPlugin || exit 1

        echo ""
        echo -e "${GREEN}========================================${NC}"
        echo -e "${GREEN}All tasks completed successfully!${NC}"
        echo -e "${GREEN}========================================${NC}"
        echo ""
        echo "Plugin location:"
        ls -lh build/distributions/*.zip 2>/dev/null
        echo ""
        echo "Next steps:"
        echo "  1) Run ./run-test.sh and select option 2 to test in sandbox IDE"
        echo "  2) Or install build/distributions/*.zip to your IDE"
        ;;
    0)
        echo "Exiting..."
        exit 0
        ;;
    *)
        echo -e "${RED}Invalid option${NC}"
        exit 1
        ;;
esac

echo ""
wait_for_key
