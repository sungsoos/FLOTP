# FLOTP

> [!NOTE]
> 완전 바이브 코딩 되었습니다.

---

### 요구 사항
- Android 8.0 (API 26) 이상
- Google Family Link 계정
- 인터넷 권한

### 설정 방법

[여기서 .apk 다운로드](https://github.com/sungsoos/FLOTP/releases/latest)

#### 방법 1: Google 로그인 (WebView)
1. **초기 실행** 시 로그인 화면 표시
2. **"Google로 로그인"** 클릭
3. WebView에서 Family Link 로그인 완료 후 **"완료"** 버튼 클릭
4. 자동으로 쿠키가 캡처되고 접근 코드 생성 시작

#### 방법 2: 브라우저에서 쿠키 직접 추출 (수동)
> **⚠️ 보안 주의**: 쿠키 값은 로그인 토큰과 동일합니다. **반드시 Quick Share** 또는 안전한 로컬 전송만 사용하세요. 다른 앱/클라우드/이메일로 전송 시 토큰 유출 위험이 있습니다.

**PC 브라우저에서:**
1. 대상 브라우저 열기
   ![1](imgs/1.png)
2. [https://familylink.google.com](https://familylink.google.com) 접속 및 로그인
   ![2](imgs/2.png)
3. 개발자 도구 열기 (**F12** 키)
   ![3](imgs/3.png)
4. **네트워크(Network)** 탭 클릭
   ![4](imgs/4.png)
5. 필터(Filter) 입력창 클릭
   ![5](imgs/5.png)
6. `Generate` 입력
   ![6](imgs/6.png)
7. **"부모 액세스 코드(Parent Access Code)"** 페이지 이동
   ![7](imgs/7.png)
8. 첫 번째 요청 결과 클릭
   ![8](imgs/8.png)
9. **요청 헤더(Request Headers)** → **Cookie** 값 복사 (Set-Cookie 아님)
   ![9](imgs/9.png)
10. **Quick Share(근처 공유)**로 휴대폰에 전송
   ![10](imgs/10.png)

**휴대폰 앱에서:**
1. **"수동으로 쿠키 입력"** 클릭
2. 복사한 쿠키 값 붙여넣기
3. **"저장"** 클릭

#### 방법 3: 수동 쿠키 입력 (기존)
1. **"수동으로 쿠키 입력"** 클릭
2. Google 쿠키 헤더 붙여넣기 (SAPISID 또는 __Secure-3PAPISID 포함)
3. **"저장"** 클릭

### 빌드 및 실행

```bash
# 프로젝트 클론
git clone <repository-url>
cd FLOTP

# Android Studio에서 열기
# Build > Make Project (Ctrl+F9)

# 실행
./gradlew installDebug
```

### 프로젝트 구조

```
app/src/main/kotlin/com/flotp/app/
├── data/
│   ├── AuthSession.kt           # 세션 데이터 모델
│   ├── FamilyLinkApi.kt         # API 인터페이스
│   ├── OkHttpFamilyLinkApi.kt   # OkHttp 구현체
│   ├── ParentAccessCodeModels.kt # API 응답 모델
│   ├── SapisidAuth.kt           # SAPISIDHASH 인증
│   └── SessionRepository.kt     # 세션 저장소
├── ui/
│   ├── auth/
│   │   └── GoogleSignInScreen.kt # WebView 로그인
│   ├── locale/
│   │   ├── AppLanguages.kt       # 언어 관리
│   │   └── LanguagePickerDialog.kt
│   ├── main/
│   │   ├── MainScreen.kt         # 메인 화면
│   │   └── MainScreenViewModel.kt
│   ├── settings/
│   │   └── SessionSettingsScreen.kt # 설정 화면
│   └── theme/
│       ├── Color.kt              # 색상 팔레트
│       ├── Theme.kt              # 테마 구성
│       └── Type.kt               # 타이포그래피
├── call/                         # 통화/다이얼러 기능
│   ├── DefaultDialerHelper.kt
│   ├── FlotpInCallService.kt
│   └── InCallActivity.kt
├── MainActivity.kt
├── Navigation.kt                 # Navigation 3 설정
└── NavigationKeys.kt             # 타입-세이프 네비게이션 키
```

### 보안 및 프라이버시

- **로컬 저장소만 사용**: 모든 데이터는 SharedPreferences에 로컬 저장
- **클라우드 없음**: 제3자 서버로 데이터 전송 없음
- **쿠키 보안**: 쿠키는 로컬 저장 후 Family Link API 호출 시에만 사용
- **오픈 소스**: 전체 네트워크 요청 투명하게 공개
- **최소 권한**: INTERNET 권한만 필요 (CALL_PHONE은 다이얼러 통합용)

### 라이선스

Apache License 2.0 - 자세한 내용은 [LICENSE](LICENSE) 파일 참조

### 면책 조항

이 도구는 Google Family Link의 비공식 도구입니다. 사용자 책임 하에 사용하세요. Google의 비공개 API를 사용하므로 예고 없이 변경될 수 있습니다. Google 또는 Family Link와 제휴하지 않습니다.

---

### Requirements
- Android 8.0 (API 26) or higher
- Google Family Link account
- Internet permission

### Setup

[Download .apk from here](https://github.com/sungsoos/FLOTP/releases/latest)

#### Method 1: Google Sign-in (WebView)
1. **Initial launch** shows sign-in screen
2. Tap **"Sign in with Google"**
3. Complete Family Link sign-in in WebView, tap **"Done"**
4. Cookies captured automatically, code generation starts

#### Method 2: Extract Cookies from Browser (Manual)
> **⚠️ Security Notice**: Cookie values are equivalent to login tokens. **Only use Quick Share** or secure local transfer. Sending via other apps/cloud/email risks token leakage.

**On PC Browser:**
1. Open target browser
   ![1](imgs/1.png)
2. Visit [https://familylink.google.com](https://familylink.google.com) and sign in
   ![2](imgs/2.png)
3. Open Developer Tools (**F12** key)
   ![3](imgs/3.png)
4. Click **Network** tab
   ![4](imgs/4.png)
5. Click filter input
   ![5](imgs/5.png)
6. Type `Generate`
   ![6](imgs/6.png)
7. Go to **Parent Access Code** page
   ![7](imgs/7.png)
8. Click first request result
   ![8](imgs/8.png)
9. **Request Headers** → Copy **Cookie** value (not Set-Cookie)
   ![9](imgs/9.png)
10. Send to phone via **Quick Share (Nearby Share)**
   ![10](imgs/10.png)

**On Phone App:**
1. Tap **"Paste Cookies Manually"**
2. Paste copied cookie value
3. Tap **"Save"**

#### Method 3: Manual Cookie Entry (Legacy)
1. Tap **"Paste Cookies Manually"**
2. Paste Google cookie header (must include SAPISID or __Secure-3PAPISID)
3. Tap **"Save"**

### Build & Run

```bash
# Clone project
git clone <repository-url>
cd FLOTP

# Open in Android Studio
# Build > Make Project (Ctrl+F9)

# Run
./gradlew installDebug
```

### Project Structure

```
app/src/main/kotlin/com/flotp/app/
├── data/
│   ├── AuthSession.kt           # Session data model
│   ├── FamilyLinkApi.kt         # API interface
│   ├── OkHttpFamilyLinkApi.kt   # OkHttp implementation
│   ├── ParentAccessCodeModels.kt # API response models
│   ├── SapisidAuth.kt           # SAPISIDHASH auth
│   └── SessionRepository.kt     # Session persistence
├── ui/
│   ├── auth/
│   │   └── GoogleSignInScreen.kt # WebView sign-in
│   ├── locale/
│   │   ├── AppLanguages.kt       # Language management
│   │   └── LanguagePickerDialog.kt
│   ├── main/
│   │   ├── MainScreen.kt         # Main screen
│   │   └── MainScreenViewModel.kt
│   ├── settings/
│   │   └── SessionSettingsScreen.kt # Settings screen
│   └── theme/
│       ├── Color.kt              # Color palette
│       ├── Theme.kt              # Theme composition
│       └── Type.kt               # Typography
├── call/                         # Call/dialer functionality
│   ├── DefaultDialerHelper.kt
│   ├── FlotpInCallService.kt
│   └── InCallActivity.kt
├── MainActivity.kt
├── Navigation.kt                 # Navigation 3 setup
└── NavigationKeys.kt             # Type-safe nav keys
```

### Security & Privacy

- **Local storage only**: All data stored locally in SharedPreferences
- **No cloud**: Zero tracking or telemetry
- **Cookie security**: Cookies never leave device except for Family Link API calls
- **Open source**: Full transparency of all network requests
- **Minimal permissions**: Only INTERNET required (CALL_PHONE for dialer integration)

### License

Apache License 2.0 - See [LICENSE](LICENSE) file for details

### Disclaimer

This is an unofficial tool for Google Family Link. Use at your own risk. The app communicates with Google's private APIs which may change without notice. Not affiliated with Google or Family Link.