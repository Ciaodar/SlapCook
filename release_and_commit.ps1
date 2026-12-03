Set-Location "c:\Users\meteh\MineDev\SlapCook"
if (!(Test-Path "releases")) {
    New-Item -ItemType Directory -Path "releases" | Out-Null
}
Copy-Item "fabric\build\libs\slapcook-fabric-1.0.0.jar" "releases\slapcook-fabric-26.3-1.0.0.jar" -Force
Copy-Item "neoforge\build\libs\slapcook-neoforge-1.0.0.jar" "releases\slapcook-neoforge-26.3-1.0.0.jar" -Force

git add -A
git commit -m "Add configurable multi-hit fire/lava cooking and Cloth Config UI"
git rev-parse HEAD
