// 루트 빌드 스크립트: 하위 모듈(app)에서 사용할 플러그인 버전을 선언만 하고
// 실제 적용(apply)은 각 모듈에서 수행한다.
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
}
