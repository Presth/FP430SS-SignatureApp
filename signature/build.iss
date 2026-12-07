[Setup]
AppName=Signature Pad Studio
AppVersion=1.0
DefaultDirName={pf}\SignatureApp
DefaultGroupName=SignatureApp
OutputDir=output
OutputBaseFilename=SignatureAppInstaller

[Files]
Source: "dist\SignatureApp.exe"; DestDir: "{app}"
Source: "dist\signature-1.0.jar"; DestDir: "{app}"
Source: "dist\FP430S.dll"; DestDir: "{app}"   ; 
Source: "dist\jre\*"; DestDir: "{app}\jre"; Flags: recursesubdirs

[Icons]
Name: "{group}\SignatureApp"; Filename: "{app}\SignatureApp.exe"
Name: "{commondesktop}\SignatureApp"; Filename: "{app}\SignatureApp.exe"