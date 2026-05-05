pipeline {
    agent any
    
    tools {
        maven 'Maven'
        jdk 'JDK 11'
    }
    
    environment {
        // Credencial de SonarQube
        SONARQUBE_SCANNER_HOME = tool 'SonarQubeScanner'
        
        // Credencial configurada en Jenkins para Slack
        SLACK_CREDENTIAL_ID = 'sonar-token'
        // Canal de destino
        SLACK_CHANNEL = '#jenkins-notifications'
        // Definición de colores
        COLOR_START = '#FFFF00' // Amarillo
        COLOR_SUCCESS = 'good'   // Verde
        COLOR_FAILURE = 'danger' // Rojo
    }
    
    stages {
        stage('Notificar Inicio') {
            steps {
                slackSend(
                    channel: env.SLACK_CHANNEL,
                    tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                    color: env.COLOR_START,
                    message: "🚀 *Iniciando Pipeline* para *ProyectoBase - Integración Continua*\n📦 *Build:* #${env.BUILD_NUMBER}\n👤 *Iniciado por:* ${env.USER_ID ?: 'Jenkins'}"
                )
            }
        }
        
        stage('Clean') {
            steps {
                echo 'Limpiando proyecto...'
                bat 'mvn clean'
            }
        }
        
        stage('Compile') {
            steps {
                echo 'Compilando proyecto...'
                bat 'mvn compile'
            }
        }
        
        stage('Test') {
            steps {
                echo 'Ejecutando pruebas...'
                bat 'mvn test'
            }
        }
        
        stage('Package') {
            steps {
                echo 'Empaquetando proyecto...'
                bat 'mvn package -DskipTests'
            }
        }
        
        stage('SonarQube Analysis') {
            steps {
                echo 'Analizando código con SonarQube...'
                withSonarQubeEnv('SonarQube') {
                    bat 'mvn sonar:sonar -Dsonar.projectKey=proyectobase -Dsonar.projectName=proyectobase -Dsonar.sources=src/main/java -Dsonar.java.binaries=target/classes'
                }
            }
        }
        
        stage('Quality Gate') {
            steps {
                script {
                    timeout(time: 5, unit: 'MINUTES') {
                        waitForQualityGate abortPipeline: false
                    }
                }
            }
        }
        
        stage('Run Application') {
            steps {
                echo 'Iniciando aplicación...'
                script {
                    bat 'start /B mvn spring-boot:run'
                    sleep(time: 45, unit: 'SECONDS')
                }
            }
        }
        
        stage('JMeter Test') {
            steps {
                echo 'Ejecutando pruebas de carga con JMeter...'
                script {
                    // Asumiendo que JMeter está instalado en C:\apache-jmeter-5.6.3
                    // Ajustar la ruta según tu instalación
                    bat 'C:\\apache-jmeter-5.6.3\\bin\\jmeter.bat -n -t jmeter_test.jmx -l results.jtl -e -o report'
                }
            }
        }
        
        stage('Stop Application') {
            steps {
                echo 'Deteniendo aplicación...'
                script {
                    bat 'taskkill /F /IM java.exe'
                }
            }
        }
    }
    
    post {
        success {
            slackSend(
                channel: env.SLACK_CHANNEL,
                tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                color: env.COLOR_SUCCESS,
                message: "✅ *Éxito en ProyectoBase - Integración Continua*\nEstado: Finalizado Correctamente\n🔢 Build: #${env.BUILD_NUMBER}\n🔗 SonarQube: http://localhost:9000/dashboard?id=proyectobase\n🔗 Detalles: ${env.RUN_DISPLAY_URL}"
            )
        }
        failure {
            slackSend(
                channel: env.SLACK_CHANNEL,
                tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                color: env.COLOR_FAILURE,
                message: "❌ *Fallo en ProyectoBase - Integración Continua*\nEstado: Error detectado\n🔢 Build: #${env.BUILD_NUMBER}\n🚨 Revisar logs: ${env.RUN_DISPLAY_URL}"
            )
        }
        aborted {
            slackSend(
                channel: env.SLACK_CHANNEL,
                tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                color: 'warning',
                message: "⚠️ *Pipeline Abortado en ProyectoBase - Integración Continua*\nBuild: #${env.BUILD_NUMBER}"
            )
        }
        always {
            echo 'Pipeline finalizado'
        }
    }
}
