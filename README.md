# AOS Hijack PoC

안드로이드 앱 보안 점검에서 Task Hijacking과 Overlay 방어 적용 여부를 확인하기 위한 PoC입니다.

허가받은 테스트 단말과 점검 대상에서만 사용하세요.

## 빌드 환경

- JDK 17
- Android SDK 36
- Python 3

프로젝트 루트에서 `build.py`를 실행하면 APK가 `dist/TaskHijack.apk`로 복사됩니다. `-p`를 생략하면 현재 디렉터리를 프로젝트 경로로 사용합니다.

## 기능별 빌드

Task Hijacking과 Overlay는 각각 켜거나 끌 수 있습니다. 원하는 점검 방식에 맞는 명령을 사용하세요.

### Task Hijacking만 사용

마지막 위치 인자는 Task Hijacking 대상 앱의 패키지명입니다. 이 값이 PoC 앱의 `taskAffinity`로 설정됩니다.

```bash
python build.py com.target.app --task-hijacking true --overlay false
```

Task Hijacking을 활성화하면 대상 패키지명은 필수입니다. `--task-hijacking`의 기본값은 `true`이므로 다음과 같이 줄여 쓸 수도 있습니다.

```bash
python build.py com.target.app --overlay false
```

### Overlay만 사용

Task Hijacking을 끄면 위치 인자를 입력하지 않아도 됩니다. `--overlay-target`에는 실행 여부를 감지할 대상 앱의 패키지명을 지정합니다.

```bash
python build.py --task-hijacking false --overlay true --overlay-target com.target.app
```

빌드한 APK를 설치한 뒤 다음 두 설정을 직접 허용해야 합니다.

1. PoC 앱을 실행하고 `다른 앱 위에 표시` 권한 허용
2. Android 접근성 설정에서 `Overlay PoC 감지 서비스` 활성화

설정이 끝난 상태에서 `--overlay-target`으로 지정한 앱을 실행하면 화면 중앙에 점검용 Overlay가 표시됩니다. 대상 앱에서 `HIDE_OVERLAY_WINDOWS` 권한과 `setHideOverlayWindows(true)`가 적용되어 있다면 Overlay가 보이지 않아야 합니다.

### 두 기능 모두 사용

Task Hijacking 대상과 Overlay 감지 대상을 각각 지정합니다. 두 값은 점검 목적에 따라 같을 수도 있고 다를 수도 있습니다.

```bash
python build.py com.task.target \
  --task-hijacking true \
  --overlay true \
  --overlay-target com.overlay.target
```

### 두 기능 모두 사용하지 않음

UI나 빌드 동작만 확인하려는 경우 두 기능을 모두 끌 수 있습니다.

```bash
python build.py --task-hijacking false --overlay false
```

## 화면 문구 변경

`brand_title`과 `brand_subtitle`은 빌드 옵션으로 변경할 수 있습니다. 옵션을 생략하면 `strings.xml`의 기존 값이 유지됩니다.

```bash
python build.py com.target.app \
  --task-hijacking true \
  --overlay false \
  --brand-title "Sample Bank" \
  --brand-subtitle "Security Test"
```

Windows PowerShell에서는 여러 줄 명령의 `\` 대신 백틱(`)을 사용하거나 한 줄로 입력하면 됩니다.

## 옵션 정리

- `package`: Task Hijacking 대상 패키지명. `--task-hijacking true`일 때 필수
- `--task-hijacking true|false`: Task Hijacking 사용 여부. 기본값 `true`
- `--overlay true|false`: Overlay 사용 여부. 생략하면 소스에 설정된 값 유지
- `--overlay-target PACKAGE`: Overlay가 감지할 대상 패키지명. 생략하면 소스의 `TARGET_PACKAGE` 값 유지
- `--brand-title TEXT`: `brand_title` 변경. 생략하면 기존 값 유지
- `--brand-subtitle TEXT`: `brand_subtitle` 변경. 생략하면 기존 값 유지
- `-p`, `--project PATH`: Android 프로젝트 경로. 생략하면 현재 디렉터리 사용

전체 옵션은 다음 명령으로 확인할 수 있습니다.

```bash
python build.py --help
```

빌드 과정에서 변경된 Manifest, Kotlin, 문자열 리소스는 APK 생성 후 원래 상태로 복구됩니다.

## 직접 빌드

빌드 스크립트를 사용하지 않고 Gradle Wrapper로도 빌드할 수 있습니다.

```bash
./gradlew assembleDebug
```

디버그 APK는 `app/build/outputs/apk/debug/app-debug.apk`에 생성됩니다.
