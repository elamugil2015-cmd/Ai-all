OmniVoice AI - Gradle Wrapper configuration

Place the included gradle/ folder in the project root, beside settings.gradle.

Important:
This ZIP contains gradle-wrapper.properties only. A complete standard Gradle
Wrapper also needs gradlew, gradlew.bat, and gradle/wrapper/gradle-wrapper.jar.

Your current GitHub Actions workflow uses the installed Gradle command
("gradle assembleDebug"), so it does not require the wrapper files to build.

To generate the complete wrapper on a computer with Gradle 8.9 installed,
run this from the project root:
    gradle wrapper --gradle-version 8.9

Then commit gradlew, gradlew.bat, and the contents of gradle/wrapper/.
