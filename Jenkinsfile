// Jenkins pipeline za POPApp (Vježbe 10 - DevOps, zadatak 3)
// Build -> unit testovi -> arhiviranje APK-a -> isporuka na Firebase App Distribution.
//
// Preduvjeti na Jenkinsu (Windows agent):
//  - Global properties -> Environment variables: ANDROID_HOME (putanja do Android SDK-a)
//  - Tools -> JDK installations: JDK 17+ pod imenom "jdk17"
//  - Credentials -> Secret file s ID-em "firebase-service-account" (JSON ključ iz Firebase konzole)
//  - Node.js + Firebase CLI (npm install -g firebase-tools) dostupni na PATH-u servisa
//  - FIREBASE_APP_ID: App ID iz Firebase konzole (Project settings -> General -> Your apps)

pipeline {
    agent any

    tools {
        jdk 'jdk17'
    }

    parameters {
        string(name: 'FIREBASE_APP_ID', defaultValue: '', description: 'Firebase App ID, npr. 1:123456789:android:abc123')
        string(name: 'TESTER_GROUPS', defaultValue: 'testers', description: 'Firebase App Distribution grupa testera')
    }

    environment {
        // Firebase CLI je instaliran globalno preko npm-a; Jenkins servis ne vidi korisnički PATH
        PATH = "C:\\Program Files\\nodejs;C:\\Users\\lukac\\AppData\\Roaming\\npm;${env.PATH}"
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Clean build') {
            steps {
                bat 'gradlew.bat clean assembleDebug --no-daemon --console=plain'
            }
        }

        stage('Unit testovi') {
            steps {
                bat 'gradlew.bat test --no-daemon --console=plain'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/build/test-results/**/*.xml'
                }
            }
        }

        stage('Arhiviranje APK-a') {
            steps {
                archiveArtifacts artifacts: 'app/build/outputs/apk/debug/*.apk', fingerprint: true, onlyIfSuccessful: true
            }
        }

        stage('Isporuka na Firebase App Distribution') {
            when {
                expression { return params.FIREBASE_APP_ID?.trim() }
            }
            steps {
                withCredentials([file(credentialsId: 'firebase-service-account', variable: 'GOOGLE_APPLICATION_CREDENTIALS')]) {
                    bat """
                        firebase appdistribution:distribute "app\\build\\outputs\\apk\\debug\\app-debug.apk" ^
                          --app ${params.FIREBASE_APP_ID} ^
                          --groups "${params.TESTER_GROUPS}" ^
                          --release-notes "Jenkins build #${env.BUILD_NUMBER}"
                    """
                }
            }
        }
    }

    post {
        success { echo 'Build SUCCESSFUL' }
        failure { echo 'Build FAILURE' }
    }
}
