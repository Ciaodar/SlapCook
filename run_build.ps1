$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
Set-Location "c:\Users\meteh\MineDev\SlapCook"
.\gradlew.bat clean :common:test :fabric:build :neoforge:build
