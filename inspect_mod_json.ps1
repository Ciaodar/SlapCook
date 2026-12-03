$jar = "C:\Program Files\Java\jdk-25\bin\jar.exe"
& $jar xf "c:\Users\meteh\MineDev\SlapCook\fabric\build\libs\slapcook-fabric-1.0.0.jar" fabric.mod.json
Get-Content fabric.mod.json
Remove-Item fabric.mod.json
