# AOS Hijack PoC

안드로이드 앱 보안 점검에서 Task Hijacking과 Overlay 방어 적용 여부를 확인하기 위한 PoC입니다.

허가받은 테스트 단말과 점검 대상에서만 사용하세요.

## 빌드 환경

- JDK 17
- Android SDK 36
- Python 3

프로젝트 루트에서 `build.py`를 실행하면 APK가 `dist/TaskHijack.apk`로 복사됩니다. `-p`를 생략하면 현재 디렉터리를 프로젝트 경로로 사용합니다.

## 사용 방법

Task Hijacking 점검용 빌드:

```bash
python build.py com.target.app
```

Task Hijacking을 끄고 Overlay 점검 기능만 사용하는 경우:

```bash
python build.py --task-hijacking false --overlay true --overlay-target com.target.app
```

두 기능을 모두 지정하는 경우:

```bash
python build.py com.target.app \
  --task-hijacking true \
  --overlay true \
  --overlay-target com.target.app
```

화면에 표시되는 이름도 빌드할 때 바꿀 수 있습니다.

```bash
python build.py com.target.app \
  --brand-title "Sample Bank" \
  --brand-subtitle "Security Test"
```

Windows PowerShell에서는 여러 줄 명령의 `\` 대신 백틱(`)을 사용하거나 한 줄로 입력하면 됩니다.

### 옵션

- `package`: Task Hijacking 대상 패키지명. Task Hijacking이 활성화된 경우 필수
- `--task-hijacking true|false`: Task Hijacking 기능 사용 여부. 기본값 `true`
- `--overlay true|false`: Overlay 기능 사용 여부
- `--overlay-target PACKAGE`: Overlay 표시를 감지할 대상 패키지명
- `--brand-title TEXT`: 화면의 `brand_title` 변경
- `--brand-subtitle TEXT`: 화면의 `brand_subtitle` 변경
- `-p`, `--project PATH`: 빌드할 Android 프로젝트 경로. 기본값은 현재 디렉터리

전체 옵션은 다음 명령으로 확인할 수 있습니다.

```bash
python build.py --help
```

## Overlay 점검

Overlay 기능을 활성화한 APK는 처음 실행할 때 `다른 앱 위에 표시` 권한을 안내합니다. 권한을 허용한 다음 Android 접근성 설정에서 `Overlay PoC 감지 서비스`를 활성화해야 합니다.

설정이 끝난 상태에서 `--overlay-target`으로 지정한 앱을 실행하면 화면 중앙에 점검용 Overlay가 표시됩니다. 대상 앱이 `HIDE_OVERLAY_WINDOWS` 권한과 `setHideOverlayWindows(true)`를 적용했다면 Overlay가 보이지 않아야 합니다.

## 직접 빌드

빌드 스크립트를 사용하지 않고 Gradle Wrapper로도 빌드할 수 있습니다.

```bash
./gradlew assembleDebug
```

디버그 APK는 `app/build/outputs/apk/debug/app-debug.apk`에 생성됩니다.
