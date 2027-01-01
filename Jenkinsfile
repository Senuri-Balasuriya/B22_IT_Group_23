// The QA Training App must already be running where BASE_URL points.
// The Jenkins agent needs JDK 21, Maven and Google Chrome on its PATH.
pipeline {
    agent any
    parameters {
        string(name: 'BASE_URL', defaultValue: 'http://localhost:8081', description: 'Application under test')
        string(name: 'TAGS', defaultValue: 'not @wip', description: 'Cucumber tags, for example @M4 and @api')
    }
    stages {
        stage('Test') {
            steps {
                script {
                    // Test failures mark the build UNSTABLE instead of stopping it
                    def command = "mvn -B clean test -Dmaven.test.failure.ignore=true -Dheadless=true " +
                            "-Dbase.url=${params.BASE_URL} \"-Dcucumber.filter.tags=${params.TAGS}\""
                    if (isUnix()) { sh command } else { bat command }
                }
            }
        }
    }
    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/cucumber.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: 'target/report.html, target/summary.txt'
        }
    }
}
