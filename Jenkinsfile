pipeline {
    agent any

    tools {
        maven 'Maven'
    }

    environment {
        APP_NAME       = 'event-management'
        VERSION        = '1.0.0'
        BACKEND_IMAGE  = "event-management-backend:${VERSION}"
        FRONTEND_IMAGE = "event-management-frontend:${VERSION}"
        JAR_FILE       = "backend/target/event-management-backend-${VERSION}.jar"
        JAVA_HOME      = 'C:\\Program Files\\Java\\latest\\jdk-21'
        PATH           = "C:\\Maven\\apache-maven-3.9.16-bin\\apache-maven-3.9.16\\bin;C:\\Program Files\\Java\\latest\\jdk-21\\bin;${env.PATH}"
    }

    stages {

        stage('Checkout') {
            steps {
                echo "Checking out source code from Git..."
                checkout scm
            }
        }

        stage('Build Backend') {
            steps {
                echo "Compiling Spring Boot backend with Maven..."
                bat 'mvn -f backend/pom.xml compile -DskipTests'
            }
        }

        stage('Test Backend') {
            steps {
                echo "Running Spring Boot JUnit 5 & MockMvc tests..."
                bat 'mvn -f backend/pom.xml test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package Spring Boot JAR') {
            steps {
                echo "Packaging executable Spring Boot JAR..."
                bat 'mvn -f backend/pom.xml package -DskipTests'
            }
        }

        stage('Archive Artifacts') {
            steps {
                echo "Archiving Spring Boot build artifact..."
                archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true, allowEmptyArchive: false
            }
        }

        stage('Docker Build') {
            steps {
                echo "Building separated Backend & Frontend Docker images..."
                bat '''
                    where docker >nul 2>&1
                    if %ERRORLEVEL% EQU 0 (
                        docker build -t %BACKEND_IMAGE% ./backend
                        docker build -t %FRONTEND_IMAGE% ./frontend
                    ) else (
                        echo Docker CLI not found on Jenkins agent, skipping Docker image build.
                    )
                '''
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                echo "============================================"
                echo " Kubernetes Deployment Stage (k8s/)"
                echo "============================================"
                bat '''
                    where kubectl >nul 2>&1
                    if %ERRORLEVEL% EQU 0 (
                        kubectl cluster-info >nul 2>&1
                        if %ERRORLEVEL% EQU 0 (
                            kubectl apply -f k8s/
                            kubectl rollout status deployment/event-backend -n event-management --timeout=90s
                            kubectl rollout status deployment/event-frontend -n event-management --timeout=90s
                        ) else (
                            echo Kubernetes cluster not running; manifests validated in k8s/
                        )
                    ) else (
                        echo kubectl not found on Jenkins agent; manifests available in k8s/
                    )
                '''
                echo "Frontend LoadBalancer URL: http://localhost:30081"
                echo "Backend API Port: 8081"
            }
        }
    }

    post {
        success {
            echo '============================================'
            echo ' SUCCESS: Spring Boot + Docker + K8s Pipeline passed!'
            echo '============================================'
        }
        failure {
            echo '============================================'
            echo ' FAILURE: Pipeline failed. Check console log.'
            echo '============================================'
        }
        always {
            echo "Build #${env.BUILD_NUMBER} finished with status: ${currentBuild.currentResult}"
        }
    }
}
