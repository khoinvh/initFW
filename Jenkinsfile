// Jenkins pipeline. Needs: JDK 11+ and Maven tools configured, Allure Jenkins plugin (optional),
// and Chrome on the agent, or a Selenium Grid URL in REMOTE_URL.
pipeline {
    agent any

    parameters {
        choice(name: 'SUITE', choices: ['testng.xml', 'testng-smoke.xml', 'testng-cross-browser.xml'], description: 'TestNG suite')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Browser')
        string(name: 'REMOTE_URL', defaultValue: '', description: 'Selenium Grid URL, empty = local browser')
        string(name: 'BASE_URL', defaultValue: '', description: 'Override base.url (empty = config.properties)')
    }

    options {
        timeout(time: 60, unit: 'MINUTES')
    }

    stages {
        stage('Test') {
            steps {
                script {
                    def args = "-Dsuite=${params.SUITE} -Dbrowser=${params.BROWSER} -Dheadless=true"
                    if (params.REMOTE_URL?.trim()) { args += " -Dremote.url=${params.REMOTE_URL}" }
                    if (params.BASE_URL?.trim()) { args += " -Dbase.url=${params.BASE_URL}" }
                    sh "./mvnw -B test ${args}"
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/TEST-*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: 'target/screenshots/**, target/logs/**'
            script {
                try {
                    allure results: [[path: 'target/allure-results']]
                } catch (ignored) {
                    echo 'Allure plugin not installed, skipping report'
                }
            }
        }
    }
}
