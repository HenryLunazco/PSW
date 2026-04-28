pipeline {
    agent any

    environment {
        // ID de la credencial configurada en Jenkins para Slack
        SLACK_CREDENTIAL_ID = 'slack-bot-token'
        // Canal de destino
        SLACK_CHANNEL = '#tech-pagos'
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
                    message: "🚀 *Iniciando Pipeline* para *TechTrend-Pagos*\n📦 *Build:* #${env.BUILD_NUMBER}\n👤 *Iniciado por:* ${env.USER_ID ?: 'Jenkins'}"
                )
            }
        }

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo '📦 Compilando con Maven...'
                // sh './mvnw clean compile' // Descomentar para ejecución real
                sh 'echo "Simulando compilación exitosa..."'
            }
        }

        stage('Unit Tests') {
            steps {
                echo '🧪 Ejecutando Pruebas Unitarias...'
                // sh './mvnw test' // Descomentar para ejecución real
                script {
                    // Simulación de prueba: cambia a 1 para ver el error en Slack
                    def testResult = 0 
                    if (testResult != 0) {
                        error "Pruebas fallidas"
                    }
                }
                echo '✅ Pruebas superadas con éxito.'
            }
        }
    }

    post {
        success {
            slackSend(
                channel: env.SLACK_CHANNEL,
                tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                color: env.COLOR_SUCCESS,
                message: "✅ *Éxito en TechTrend-Pagos*\nEstado: Finalizado Correctamente\n🔢 Build: #${env.BUILD_NUMBER}\n🔗 Detalles: ${env.RUN_DISPLAY_URL}"
            )
        }
        failure {
            slackSend(
                channel: env.SLACK_CHANNEL,
                tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                color: env.COLOR_FAILURE,
                message: "❌ *Fallo en TechTrend-Pagos*\nEstado: Error detectado\n🔢 Build: #${env.BUILD_NUMBER}\n🚨 Revisar logs: ${env.RUN_DISPLAY_URL}"
            )
        }
        aborted {
            slackSend(
                channel: env.SLACK_CHANNEL,
                tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                color: 'warning',
                message: "⚠️ *Pipeline Abortado en TechTrend-Pagos*\nBuild: #${env.BUILD_NUMBER}"
            )
        }
    }
}
