#define MyAppName "Delivery Dispatch"
#define MyAppVersion "0.1.0"
#define MyAppPublisher "Delivery Dispatch"
#define MyAppExeName "start-delivery-dispatch.bat"

[Setup]
AppId={{3F196F7A-6DAF-40A7-A07A-5F6000B67801}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
DefaultDirName={autopf}\Delivery Dispatch
DefaultGroupName={#MyAppName}
OutputBaseFilename=DeliveryDispatchSetup
Compression=lzma
SolidCompression=yes
WizardStyle=modern

[Files]
Source: "payload\backend\delivery-dispatch.jar"; DestDir: "{app}\backend"; Flags: ignoreversion
Source: "payload\jre\*"; DestDir: "{app}\jre"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "payload\postgres\*"; DestDir: "{app}\postgres"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "payload\scripts\*"; DestDir: "{app}\scripts"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\Delivery Dispatch"; Filename: "{app}\scripts\{#MyAppExeName}"
Name: "{commondesktop}\Delivery Dispatch"; Filename: "{app}\scripts\{#MyAppExeName}"

[Run]
Filename: "{app}\scripts\init-database.bat"; Description: "Initialize local database"; Flags: runhidden waituntilterminated
Filename: "{app}\scripts\{#MyAppExeName}"; Description: "Start Delivery Dispatch"; Flags: nowait postinstall skipifsilent
