# M4 (Sales) and M5 (Users, plant details) test automation
Cucumber + Selenium + REST Assured

## You need
JDK 21, MySQL 8, Google Chrome, IntelliJ IDEA, and internet for the first run (Maven downloads libraries).

## Layout
    src/test/java/group23/
      RunCucumberTest.java
      base/      BaseApi, BasePage, Browser
      config/    ConfigReader
      context/   TestContext (data shared within a scenario)
      utils/     Names, TestData, MemberSummary
      api/       REST Assured calls: common, m4, m5
      pages/     Selenium page objects: common, m4, m5
      steps/     Cucumber steps: common, m4, m5
    src/test/resources/
      config.properties, junit-platform.properties
      features/  m4, m5
      data/      m4, m5

To add a module, add a folder with its name under api, pages, steps, features and data,
and add its member to utils/MemberSummary.java.

## Run
1. Start the app and check http://localhost:8080/api/health shows UP.
2. IntelliJ: open this folder, let Maven reload, then run src/test/java/group23/RunCucumberTest.java.
3. Open target/report.html. Failed UI tests include a screenshot.

## Run from a terminal
    mvn test                                              (all 63)
    mvn test "-Dcucumber.filter.tags=not @new"            (the 60 original test cases)
    mvn test "-Dcucumber.filter.tags=@M4 and @api"        (one module and type)
    mvn test "-Dcucumber.filter.tags=@M4-UI-13"           (one test)
Add -Dheadless=true to hide the browser.

## Summary
After a run, a table per member (tests, passed, failed, bugs) is printed in the console and saved to
target/summary.txt. A bug is counted when a scenario with its @BUG tag fails, so check that the app is
running: if it is down, every failure is still counted against the tagged bugs.

## Where the automation differs from the sheet
- Each scenario creates its own data, so fixed ids (plant 5, sale 2) and names are not used.
- M4-UI-04 filters by today and yesterday (Sri Lanka days), because past sales cannot be created.
- M4-UI-09 uses the Mint plant in the data (the sheet's step says "Fern").
- M4-UI-05 checks the page's own wording, "Sold to" must be on or after "Sold from". The sheet's text is the API message.
- M4-UI-14 checks that deleting the sale adds the sold quantity back. BUG-M4-008 is failed by M4-UI-13.
- M5 accounts are registered with the X-Requested-With header to get round BUG-M5-011.
