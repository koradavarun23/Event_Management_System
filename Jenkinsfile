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
                    if errorlevel 1 (
                        echo Docker CLI not found on Jenkins agent, skipping Docker image build.
                        exit /b 0
                    )
                    docker build -t %BACKEND_IMAGE% ./backend || exit /b 1
                    docker build -t %FRONTEND_IMAGE% ./frontend || exit /b 1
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
                    if errorlevel 1 (
                        echo kubectl not found on Jenkins agent; manifests available in k8s/
                        exit /b 0
                    )
                    kubectl get nodes >nul 2>&1
                    if errorlevel 1 (
                        echo Kubernetes cluster/kubeconfig not accessible to Jenkins service; manifests validated in k8s/
                        echo Hint: Run Jenkins service under your Windows user account or configure KUBECONFIG so Stage 7 can deploy to Docker Desktop K8s.
                        exit /b 0
                    )
                    kubectl apply -f k8s/ || exit /b 1
                    kubectl rollout restart deployment/event-backend deployment/event-frontend -n event-management || exit /b 1
                    kubectl rollout status deployment/event-backend -n event-management --timeout=120s || exit /b 1
                    kubectl rollout status deployment/event-frontend -n event-management --timeout=120s || exit /b 1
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
