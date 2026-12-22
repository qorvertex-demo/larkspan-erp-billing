// erp-billing's build. It deploys into the same WildFly hosts as
// erp-order-service, through erp-ops's playbook.
pipeline {
    agent { label 'maven-jdk8' }

    options {
        buildDiscarder(logRotator(numToKeepStr: '30'))
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B clean package'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Archive') {
            steps {
                archiveArtifacts 'target/erp-billing.war'
            }
        }

        stage('Deploy') {
            when { branch 'main' }
            steps {
                dir('ops') {
                    git url: 'https://github.com/qorvertex-demo/larkspan-erp-ops.git', branch: 'main', credentialsId: 'github-larkspan'
                }
                sshagent(['ansible-ssh']) {
                    sh '''
                        cd ops
                        ansible-playbook -i inventory/production.ini playbooks/erp-billing.yml \
                            -e war_file=$WORKSPACE/target/erp-billing.war
                    '''
                }
            }
        }
    }
}
