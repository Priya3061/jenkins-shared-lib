def call(Map cfg = [:]) {
    pipeline {
        agent any

        parameters {
            choice(name: 'ACTION', choices: ['apply', 'destroy'], description: 'Run terraform apply or destroy')
        }

        options {
            timestamps()
            disableConcurrentBuilds()
        }

        stages {
            stage('Checkout') {
                steps {
                    checkout scm
                }
            }

            stage('Terraform Init (Registry Providers)') {
                steps {
                    dir(cfg.workDir) {
                        sh 'terraform init -input=false'
                    }
                }
            }

            stage('Terraform Validate & Plan') {
                steps {
                    dir(cfg.workDir) {
                        sh 'terraform validate'
                        script {
                            if (params.ACTION == 'destroy') {
                                sh "terraform plan -destroy -var-file=${cfg.varFile} -out=tfplan -input=false"
                            } else {
                                sh "terraform plan -var-file=${cfg.varFile} -out=tfplan -input=false"
                            }
                        }
                    }
                }
            }

            stage('Terraform Apply / Destroy') {
                steps {
                    dir(cfg.workDir) {
                        sh 'terraform apply -auto-approve -input=false tfplan'
                    }
                }
            }
        }

        post {
            always {
                dir(cfg.workDir) {
                    sh 'rm -f tfplan'
                }
            }
        }
    }
}
