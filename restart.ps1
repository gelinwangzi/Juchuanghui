Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force
$mvn = Get-Command mvn -ErrorAction SilentlyContinue
if (-not $mvn) { $mvn = "mvn" }
& $mvn -f "D:\idea项目\个人项目\resource-middle-platform\after-project\pom.xml" clean compile -q
