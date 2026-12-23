# BEJV27-2st-4TEAM

HeartBit (취향저격) — 미팅·소개팅 매칭 서비스 백엔드 (Spring Boot + MySQL + Redis)

---

## ✅ develop 머지 후 꼭 해야 할 것

`chore/jenkins` 브랜치가 합쳐지면서 로컬 실행 방식이 일부 바뀌었습니다. 아래 3가지를 먼저 확인하세요.

- [ ] **IntelliJ 실행 구성에 `JWT_SECRET` 환경 변수 추가** — 없으면 앱이 아예 안 뜹니다 (기본값이 제거됨)
- [ ] **Docker로 실행할 사람은 프로젝트 루트에 `.env` 파일 생성** — git에 올라가지 않으므로 각자 만들어야 합니다
- [ ] **관리자 페이지를 쓸 사람은 내 계정 role을 `ROLE_ADMIN`으로 변경 후 재로그인** — 이제 `/admin`은 관리자만 들어갈 수 있습니다

---

## 방법 1. IntelliJ로 실행 (로컬 MySQL, 포트 3306)

### 1) DB 접속 정보
`backend/src/main/resources/db.properties.example`을 복사해 같은 폴더에 `db.properties`로 만들고 값을 채웁니다.

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/heartbit?serverTimezone=Asia/Seoul
db.username=root
db.password=내_로컬_MySQL_비밀번호
```

> `db.properties`는 git에 올리지 마세요.

### 2) 환경 변수 (Run → Edit Configurations → `BackendApplication` → Environment variables)

| 변수 | 필수 | 설명 |
|---|---|---|
| `JWT_SECRET` | **필수** | JWT 서명 키. 32바이트(32자) 이상 아무 문자열. 팀원끼리 같을 필요 없음 |
| `TOSS_SECRET_KEY` | 선택 | 토스페이먼츠 시크릿 키 (결제 승인 테스트 시) |
| `TOSS_CLIENT_KEY` | 선택 | 토스페이먼츠 클라이언트 키 (결제창 띄울 때) |

입력 예: `JWT_SECRET=아무거나32자이상인긴문자열;TOSS_SECRET_KEY=test_sk_...`

> 메뉴가 안 보이면 상단 실행 버튼 옆 드롭다운 → **Edit Configurations...**, 또는 왼쪽 위 `≡` → Run → Edit Configurations

---

## 방법 2. Docker Compose로 실행 (컨테이너 MySQL, 호스트 포트 3308)

### 1) `.env` 파일 만들기 (프로젝트 루트)

```dotenv
MYSQL_ROOT_PASSWORD=원하는_루트_비밀번호
DB_PASSWORD=원하는_앱_DB_비밀번호
JWT_SECRET=32자_이상_아무_문자열
# TAG=latest   (선택, 이미지 태그)
```

### 2) 실행 / 종료

```bash
docker compose up -d --build   # 빌드 후 실행 (http://localhost:8080)
docker compose logs -f app     # 앱 로그 보기
docker compose down            # 종료 (DB 데이터는 유지)
docker compose down -v         # 종료 + DB 볼륨 삭제 (데이터 전부 사라짐)
```

### 3) 주의할 점
- **처음 띄우면 DB가 비어 있습니다.** 테이블(`db/schema.sql`)만 만들어지니 회원가입부터 하세요.
- **스키마는 DB 볼륨이 처음 만들어질 때만 적용됩니다.** `schema.sql`이 바뀌었거나 DB를 초기화하고 싶으면 `docker compose down -v` 후 다시 `up` 하세요.
- **IntelliJ 앱과 컨테이너 앱이 둘 다 8080 포트**를 씁니다. 동시에 띄우지 마세요.
- **IntelliJ(로컬 3306)와 Docker(컨테이너, 3308)는 서로 다른 DB**입니다. 한쪽에서 가입한 계정은 다른 쪽에 없습니다.
- 현재 `docker-compose.yml`의 app에는 `TOSS_*` 환경 변수가 없어서 **컨테이너에서는 결제 승인이 동작하지 않습니다.**

---

## CI/CD (참고)

Jenkins가 약 2분마다 저장소를 확인해 새 커밋이 있으면 자동 배포합니다.

1. 테스트 실행
2. Docker 이미지 빌드 → Docker Hub 푸시
3. 서버의 app 컨테이너만 새 이미지로 교체 (DB는 그대로)

Docker Hub·`.env` 크리덴셜은 Jenkins 서버에만 등록되어 있으므로 **팀원이 따로 설정할 것은 없습니다.**
