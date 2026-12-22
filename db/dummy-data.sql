-- =====================================================================
-- HeartBit 시연용 더미 데이터
--   실행 순서: schema.sql -> dummy-data.sql  (재실행 가능: 맨 앞에서 전부 비운다)
--   시간 값은 모두 NOW() 기준 상대값이라 언제 실행해도 "모집 중 / 마감 직후" 상태가 맞는다.
--   모든 계정 비밀번호 : Demo1234!
--
--   주요 계정
--     1  admin@heartbit.com   관리자 (ROLE_ADMIN)
--     2  host@heartbit.com    하린 (여) - 주선자 시연용
--     3  user@heartbit.com    민준 (남) - 참여자 시연용
--     27 spam@heartbit.com    광고왕 - 신고가 몰린 회원
--     29 deleted@heartbit.com 탈퇴 회원 (로그인 거부 시연)
-- =====================================================================

USE heartbit;
SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE member_restrictions;
TRUNCATE TABLE reports;
TRUNCATE TABLE chat_messages;
TRUNCATE TABLE chat_room_members;
TRUNCATE TABLE chat_rooms;
TRUNCATE TABLE payments;
TRUNCATE TABLE subscriptions;
TRUNCATE TABLE subscription_plans;
TRUNCATE TABLE participations;
TRUNCATE TABLE post_likes;
TRUNCATE TABLE comments;
TRUNCATE TABLE posts;
TRUNCATE TABLE member_agreements;
TRUNCATE TABLE follows;
TRUNCATE TABLE profile_images;
TRUNCATE TABLE profiles;
TRUNCATE TABLE member_tags;
TRUNCATE TABLE tags;
TRUNCATE TABLE members;
SET FOREIGN_KEY_CHECKS = 1;

-- 공통 비밀번호 Demo1234! (DelegatingPasswordEncoder 형식)
SET @pw = '{bcrypt}$2a$10$5tT4p61Ihtm4eOLYnDzCxeRZT5hpfZr5IkhtPOmbwHGFnGTrUg/IW';

-- ---------------------------------------------------------------------
-- members (30) : 관리자 1, 시연 주인공 2, 일반 25, 탈퇴 2
-- ---------------------------------------------------------------------
INSERT INTO members (member_id, email, password, name, nickname, gender, birth_date, phone, role, status, created_at, deleted_at) VALUES
(1,  'admin@heartbit.com',    @pw, '관리자', '하트빗관리자', 'MALE',   '1990-03-15', '010-1000-0001', 'ROLE_ADMIN', 'ACTIVE',  NOW() - INTERVAL 60 DAY, NULL),
(2,  'host@heartbit.com',     @pw, '김하린', '하린',         'FEMALE', '1997-05-21', '010-1000-0002', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 45 DAY, NULL),
(3,  'user@heartbit.com',     @pw, '이민준', '민준',         'MALE',   '1996-08-09', '010-1000-0003', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 44 DAY, NULL),
(4,  'jiwoo@heartbit.com',    @pw, '박지우', '지우',         'FEMALE', '1998-02-11', '010-1000-0004', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 40 DAY, NULL),
(5,  'seojun@heartbit.com',   @pw, '최서준', '서준',         'MALE',   '1995-11-30', '010-1000-0005', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 39 DAY, NULL),
(6,  'yuna@heartbit.com',     @pw, '정유나', '유나',         'FEMALE', '1999-07-04', '010-1000-0006', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 38 DAY, NULL),
(7,  'dohyun@heartbit.com',   @pw, '강도현', '도현',         'MALE',   '1994-04-18', '010-1000-0007', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 37 DAY, NULL),
(8,  'sua@heartbit.com',      @pw, '조수아', '수아',         'FEMALE', '2000-09-25', '010-1000-0008', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 35 DAY, NULL),
(9,  'jihoon@heartbit.com',   @pw, '윤지훈', '지훈',         'MALE',   '1997-01-07', '010-1000-0009', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 34 DAY, NULL),
(10, 'chaewon@heartbit.com',  @pw, '장채원', '채원',         'FEMALE', '1996-12-02', '010-1000-0010', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 33 DAY, NULL),
(11, 'hyunwoo@heartbit.com',  @pw, '임현우', '현우',         'MALE',   '1993-06-14', '010-1000-0011', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 31 DAY, NULL),
(12, 'seoyeon@heartbit.com',  @pw, '한서연', '서연',         'FEMALE', '2001-03-29', '010-1000-0012', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 30 DAY, NULL),
(13, 'junho@heartbit.com',    @pw, '오준호', '준호',         'MALE',   '1992-10-10', '010-1000-0013', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 28 DAY, NULL),
(14, 'minji@heartbit.com',    @pw, '서민지', '민지',         'FEMALE', '1995-08-17', '010-1000-0014', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 27 DAY, NULL),
(15, 'taeyang@heartbit.com',  @pw, '신태양', '태양',         'MALE',   '1998-05-05', '010-1000-0015', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 25 DAY, NULL),
(16, 'eunbi@heartbit.com',    @pw, '권은비', '은비',         'FEMALE', '1994-11-11', '010-1000-0016', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 24 DAY, NULL),
(17, 'siwoo@heartbit.com',    @pw, '황시우', '시우',         'MALE',   '2000-02-28', '010-1000-0017', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 22 DAY, NULL),
(18, 'dahye@heartbit.com',    @pw, '안다혜', '다혜',         'FEMALE', '1997-09-09', '010-1000-0018', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 21 DAY, NULL),
(19, 'jaemin@heartbit.com',   @pw, '송재민', '재민',         'MALE',   '1991-07-23', '010-1000-0019', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 19 DAY, NULL),
(20, 'nayeon@heartbit.com',   @pw, '류나연', '나연',         'FEMALE', '1999-04-12', '010-1000-0020', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 18 DAY, NULL),
(21, 'woojin@heartbit.com',   @pw, '전우진', '우진',         'MALE',   '1996-03-03', '010-1000-0021', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 16 DAY, NULL),
(22, 'soyoung@heartbit.com',  @pw, '홍소영', '소영',         'FEMALE', '1993-12-19', '010-1000-0022', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 15 DAY, NULL),
(23, 'gunwoo@heartbit.com',   @pw, '고건우', '건우',         'MALE',   '2002-06-06', '010-1000-0023', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 13 DAY, NULL),
(24, 'haeun@heartbit.com',    @pw, '문하은', '하은',         'FEMALE', '2003-01-15', '010-1000-0024', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 12 DAY, NULL),
(25, 'seungmin@heartbit.com', @pw, '양승민', '승민',         'MALE',   '1989-09-01', '010-1000-0025', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 10 DAY, NULL),
(26, 'yerin@heartbit.com',    @pw, '손예린', '예린',         'FEMALE', '2004-10-20', '010-1000-0026', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 9 DAY,  NULL),
(27, 'spam@heartbit.com',     @pw, '배광고', '광고왕',       'MALE',   '1995-05-15', '010-1000-0027', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 7 DAY,  NULL),
(28, 'bora@heartbit.com',     @pw, '백보라', '보라',         'FEMALE', '1998-08-08', '010-1000-0028', 'ROLE_USER',  'ACTIVE',  NOW() - INTERVAL 6 DAY,  NULL),
(29, 'deleted@heartbit.com',  @pw, '노을',   '노을',         'MALE',   '1994-02-02', '010-1000-0029', 'ROLE_USER',  'DELETED', NOW() - INTERVAL 50 DAY, NOW() - INTERVAL 5 DAY),
(30, 'deleted2@heartbit.com', @pw, '은하',   '은하',         'FEMALE', '1996-06-26', '010-1000-0030', 'ROLE_USER',  'DELETED', NOW() - INTERVAL 48 DAY, NOW() - INTERVAL 3 DAY);

-- 약관 동의 : 전 회원 SERVICE / PRIVACY 1.0
INSERT INTO member_agreements (member_id, terms_type, terms_version, agreed, agreed_at)
SELECT member_id, 'SERVICE', '1.0', TRUE, created_at FROM members;
INSERT INTO member_agreements (member_id, terms_type, terms_version, agreed, agreed_at)
SELECT member_id, 'PRIVACY', '1.0', TRUE, created_at FROM members;

-- ---------------------------------------------------------------------
-- tags : INTEREST 1~10, CHARM 11~18
-- ---------------------------------------------------------------------
INSERT INTO tags (tag_id, tag_type, name) VALUES
(1, 'INTEREST', '맛집'), (2, 'INTEREST', '카페'), (3, 'INTEREST', '여행'), (4, 'INTEREST', '운동'),
(5, 'INTEREST', '전시'), (6, 'INTEREST', '와인'), (7, 'INTEREST', '보드게임'), (8, 'INTEREST', '영화'),
(9, 'INTEREST', '음악'), (10, 'INTEREST', '반려동물'),
(11, 'CHARM', '유머'), (12, 'CHARM', '경청'), (13, 'CHARM', '다정함'), (14, 'CHARM', '솔직함'),
(15, 'CHARM', '배려'), (16, 'CHARM', '긍정'), (17, 'CHARM', '센스'), (18, 'CHARM', '리더십');

INSERT INTO member_tags (member_id, tag_id) VALUES
(2, 6), (2, 1), (2, 13), (2, 18),
(3, 7), (3, 4), (3, 11), (3, 15),
(4, 2), (4, 5), (4, 12),
(5, 7), (5, 8), (5, 11),
(6, 2), (6, 1), (6, 16),
(7, 3), (7, 4), (7, 14),
(8, 1), (8, 9), (8, 17),
(9, 6), (9, 4), (9, 15),
(10, 5), (10, 9), (10, 12),
(11, 9), (11, 11),
(12, 8), (12, 2), (12, 13),
(13, 1), (13, 3), (13, 16),
(14, 4), (14, 1), (14, 18),
(15, 3), (15, 4), (15, 11),
(16, 10), (16, 2), (16, 13),
(17, 8), (17, 9), (17, 17),
(18, 1), (18, 6), (18, 14),
(19, 5), (19, 12),
(20, 4), (20, 2), (20, 16),
(21, 1), (21, 7), (21, 15),
(22, 9), (22, 1), (22, 12),
(23, 4), (23, 8),
(24, 2), (24, 10), (24, 13),
(25, 6), (25, 3), (25, 18),
(26, 9), (26, 8), (26, 11),
(27, 1), (27, 11),
(28, 5), (28, 3), (28, 17);

-- ---------------------------------------------------------------------
-- profiles : 전 회원 (meeting_purpose : FRIEND / DATING / SERIOUS)
-- ---------------------------------------------------------------------
INSERT INTO profiles (member_id, introduction, job, region, height, mbti, meeting_purpose) VALUES
(1,  'HeartBit 운영 관리자입니다.', '운영자', '서울', 178, 'ISTJ', 'FRIEND'),
(2,  '와인 좋아하고 사람 만나는 걸 좋아해요. 분위기 좋은 모임 자주 열어요!', '마케터', '서울', 165, 'ENFJ', 'DATING'),
(3,  '보드게임이랑 러닝 좋아하는 개발자입니다. 주말엔 한강 자주 가요.', '백엔드 개발자', '서울', 177, 'ENTP', 'DATING'),
(4,  '카페 투어와 전시 관람이 취미예요. 조용한 대화 좋아합니다.', '디자이너', '서울', 162, 'INFP', 'SERIOUS'),
(5,  '영화 보고 수다 떠는 거 좋아해요. 보드게임 모임 주최 중!', '회계사', '서울', 181, 'ESFP', 'DATING'),
(6,  '맛집 찾아다니는 게 취미, 웃음 많은 편이에요.', '간호사', '경기', 160, 'ESFJ', 'DATING'),
(7,  '여행 다니면서 사진 찍는 거 좋아합니다.', '포토그래퍼', '서울', 183, 'ISTP', 'FRIEND'),
(8,  '판교 직장인, 퇴근 후 맛집 탐방러.', 'PM', '경기', 167, 'ENTJ', 'DATING'),
(9,  '와인 입문 1년차, 헬스 꾸준히 합니다.', '은행원', '서울', 179, 'ISFJ', 'SERIOUS'),
(10, '전시회와 인디 음악 좋아해요.', '큐레이터', '서울', 163, 'INFJ', 'FRIEND'),
(11, '공연 보러 다니는 걸 좋아합니다.', '음향 엔지니어', '서울', 175, 'ENFP', 'FRIEND'),
(12, '영화 덕후, 대구 토박이입니다.', '대학원생', '대구', 158, 'INTP', 'DATING'),
(13, '인천 사는 맛집러, 여행 계획 세우는 거 좋아해요.', '공무원', '인천', 176, 'ESTJ', 'SERIOUS'),
(14, '야구 직관 시즌권 보유자! 같이 응원해요.', '트레이너', '서울', 166, 'ESTP', 'DATING'),
(15, '제주에서 한 달 살기 중이에요.', '프리랜서 작가', '제주', 180, 'ENFP', 'FRIEND'),
(16, '강아지 두 마리 키워요. 산책 메이트 구해요.', '수의사', '경기', 161, 'ISFP', 'SERIOUS'),
(17, '영화와 음악 이야기 좋아합니다.', '대학생', '부산', 174, 'INFP', 'FRIEND'),
(18, '을지로 노포 마스터, 와인도 좋아해요.', '셰프', '서울', 168, 'ENTJ', 'DATING'),
(19, '전시 보고 이야기 나누는 걸 좋아해요.', '건축가', '서울', 182, 'INTJ', 'SERIOUS'),
(20, '운동 좋아하고 긍정적인 편!', '필라테스 강사', '서울', 164, 'ENFJ', 'DATING'),
(21, '맛집과 보드게임이면 언제든 OK.', '세무사', '경기', 177, 'ISTJ', 'DATING'),
(22, '음악 듣는 거 좋아하는 조용한 성격이에요.', '약사', '서울', 159, 'ISFJ', 'SERIOUS'),
(23, '운동과 영화 좋아하는 대학생입니다.', '대학생', '인천', 179, 'ESTP', 'FRIEND'),
(24, '고양이 집사, 카페 좋아해요.', '대학생', '서울', 163, 'INFP', 'DATING'),
(25, '여행과 와인을 좋아합니다.', '컨설턴트', '서울', 184, 'ENTJ', 'SERIOUS'),
(26, '음악 페스티벌 자주 가요!', '대학생', '부산', 165, 'ESFP', 'FRIEND'),
(27, '부업 정보 공유합니다. 프로필 링크 확인!', '사업가', '서울', 175, 'ESTP', 'FRIEND'),
(28, '전시와 여행 좋아해요.', '번역가', '강원', 162, 'INTJ', 'DATING'),
(29, NULL, NULL, '서울', NULL, NULL, NULL),
(30, NULL, NULL, '경기', NULL, NULL, NULL);

INSERT INTO profile_images (member_id, image_url, sort_order)
SELECT member_id, CONCAT('https://picsum.photos/seed/heartbit', member_id, '/400/400'), 0
FROM members WHERE member_id BETWEEN 2 AND 28;

-- ---------------------------------------------------------------------
-- follows
-- ---------------------------------------------------------------------
INSERT INTO follows (follower_id, following_id, created_at) VALUES
(3, 2, NOW() - INTERVAL 10 DAY), (3, 4, NOW() - INTERVAL 9 DAY), (4, 3, NOW() - INTERVAL 9 DAY),
(5, 2, NOW() - INTERVAL 8 DAY),  (6, 2, NOW() - INTERVAL 8 DAY), (2, 4, NOW() - INTERVAL 7 DAY),
(8, 3, NOW() - INTERVAL 6 DAY),  (9, 10, NOW() - INTERVAL 6 DAY), (12, 2, NOW() - INTERVAL 5 DAY),
(14, 3, NOW() - INTERVAL 4 DAY), (20, 2, NOW() - INTERVAL 3 DAY), (10, 4, NOW() - INTERVAL 2 DAY);

-- ---------------------------------------------------------------------
-- posts (15)
--   1~10 RECRUITING / 11 CLOSED(20분 전, 수락·거절 가능) / 12 CLOSED(61분 전 -> 스케줄러가 채팅방 생성)
--   13 CLOSED(어제, 채팅방 있음) / 14 CANCELLED / 15 소프트 삭제
--   meeting_purpose 에는 화면(post-form)처럼 INTEREST 태그 이름을 넣는다
--   BLIND_DATE 는 남녀 각 1명 (PostService.validateMatchCapacity)
-- ---------------------------------------------------------------------
INSERT INTO posts (post_id, member_id, match_type, title, content, meeting_purpose, region, place, meet_at,
                   male_capacity, female_capacity, status, fee, view_count, created_at, updated_at, closed_at, deleted_at) VALUES
(1,  2,  'MEETING',    '강남 와인바에서 2:2 가볍게 한잔해요',
     '와인 좋아하시는 분들 편하게 오세요! 초보도 환영이에요. 분위기 좋은 곳으로 예약해둘게요 🍷', '와인', '서울', '강남역 11번 출구 와인바',
     NOW() + INTERVAL 3 DAY, 2, 2, 'RECRUITING', 0, 132, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY, NULL, NULL),
(2,  4,  'BLIND_DATE', '성수동 카페에서 소개팅 하실 분',
     '조용한 카페에서 커피 한 잔 하면서 이야기 나눠요. 전시 좋아하시는 분이면 더 좋아요!', '카페', '서울', '성수동 카페거리',
     NOW() + INTERVAL 2 DAY, 1, 1, 'RECRUITING', 0, 210, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NULL, NULL),
(3,  5,  'MEETING',    '홍대 보드게임 카페 3:3 미팅',
     '보드게임 하면서 자연스럽게 친해져요. 룰 몰라도 다 알려드립니다!', '보드게임', '서울', '홍대입구역 보드게임 카페',
     NOW() + INTERVAL 5 DAY, 3, 3, 'RECRUITING', 0, 98, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, NULL, NULL),
(4,  8,  'MEETING',    '판교 직장인 퇴근 후 2:2 맛집 탐방',
     '판교 근처 직장인분들 퇴근하고 맛있는 거 먹어요. 메뉴는 같이 정해요!', '맛집', '경기', '판교역 근처',
     NOW() + INTERVAL 4 DAY, 2, 2, 'RECRUITING', 0, 76, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY, NULL, NULL),
(5,  7,  'BLIND_DATE', '해운대 바다 보면서 산책 소개팅',
     '해운대 산책하고 저녁 먹어요. 사진 찍는 거 좋아하시는 분 환영!', '여행', '부산', '해운대 해수욕장',
     NOW() + INTERVAL 6 DAY, 1, 1, 'RECRUITING', 0, 54, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY, NULL, NULL),
(6,  10, 'MEETING',    '전시 좋아하는 분들 4:4 모여요',
     '국립현대미술관 전시 보고 근처에서 저녁 먹어요. 전시 이야기 나눌 분들!', '전시', '서울', '국립현대미술관 서울관',
     NOW() + INTERVAL 8 DAY, 4, 4, 'RECRUITING', 5000, 41, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY, NULL, NULL),
(7,  13, 'MEETING',    '송도 센트럴파크 피크닉 2:2',
     '날 좋을 때 피크닉 가요! 돗자리랑 간식은 제가 준비할게요.', '여행', '인천', '송도 센트럴파크',
     NOW() + INTERVAL 7 DAY, 2, 2, 'RECRUITING', 0, 33, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NULL, NULL),
(8,  12, 'BLIND_DATE', '영화 한 편 같이 보실 분 (대구)',
     '동성로에서 영화 보고 밥 먹어요. 장르는 같이 골라요!', '영화', '대구', '동성로 CGV',
     NOW() + INTERVAL 3 DAY, 1, 1, 'RECRUITING', 0, 27, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY, NULL, NULL),
(9,  15, 'MEETING',    '제주 한 달 살기 중, 오름 같이 가요 2:2',
     '새별오름 일몰 보러 가요. 렌터카 있어서 픽업 가능합니다.', '여행', '제주', '새별오름',
     NOW() + INTERVAL 10 DAY, 2, 2, 'RECRUITING', 0, 64, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, NULL, NULL),
(10, 16, 'MEETING',    '반려견 동반 산책 미팅 2:2',
     '강아지 키우시는 분들 같이 산책해요. 애견 카페도 들를 예정이에요 🐶', '반려동물', '경기', '분당 율동공원',
     NOW() + INTERVAL 9 DAY, 2, 2, 'RECRUITING', 0, 19, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NULL, NULL),
(11, 18, 'MEETING',    '을지로 노포 투어 2:2',
     '을지로 노포 두세 곳 돌아요. 마감했고 곧 최종 확정할게요!', '맛집', '서울', '을지로3가역',
     NOW() + INTERVAL 1 DAY, 2, 2, 'CLOSED', 0, 88, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 20 MINUTE, NOW() - INTERVAL 20 MINUTE, NULL),
(12, 14, 'MEETING',    '잠실 야구 직관 2:2',
     '주말 잠실 경기 같이 응원해요! 티켓은 제가 예매해둘게요 ⚾', '운동', '서울', '잠실야구장',
     NOW() + INTERVAL 2 DAY, 2, 2, 'CLOSED', 0, 120, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 61 MINUTE, NOW() - INTERVAL 61 MINUTE, NULL),
(13, 2,  'MEETING',    '연남동 브런치 2:2 (확정)',
     '연남동 브런치 맛집에서 만나요. 확정된 분들은 채팅방에서 이야기해요!', '맛집', '서울', '연남동 경의선숲길',
     NOW() + INTERVAL 1 DAY, 2, 2, 'CLOSED', 0, 156, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NULL),
(14, 11, 'MEETING',    '이태원 루프탑 파티 3:3',
     '사정이 생겨서 이번 모임은 취소합니다. 죄송해요 🙏', '음악', '서울', '이태원 루프탑 바',
     NOW() + INTERVAL 4 DAY, 3, 3, 'CANCELLED', 0, 45, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 2 DAY, NULL, NULL),
(15, 19, 'BLIND_DATE', '광안리 야경 소개팅',
     '작성자가 삭제한 게시글입니다.', '여행', '부산', '광안리 해변',
     NOW() + INTERVAL 5 DAY, 1, 1, 'RECRUITING', 0, 12, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 2 DAY, NULL, NOW() - INTERVAL 2 DAY);

-- ---------------------------------------------------------------------
-- participations
--   앱은 주선자 행(is_host=TRUE)을 만들지 않으므로 신청자만 넣는다
--   1번 글(host 계정): 남자 정원 2명에 남자 신청자 4명 -> 2명 수락 뒤 3번째는 "모집 인원이 다 찼습니다"
-- ---------------------------------------------------------------------
INSERT INTO participations (post_id, member_id, is_host, message, status, decided_at, created_at) VALUES
(1, 5,  FALSE, '와인 좋아해요! 꼭 참여하고 싶습니다.',         'APPLIED',  NULL, NOW() - INTERVAL 40 HOUR),
(1, 7,  FALSE, '사진 찍는 거 좋아하는 도현입니다 :)',          'APPLIED',  NULL, NOW() - INTERVAL 36 HOUR),
(1, 9,  FALSE, '와인 입문 1년차예요. 잘 부탁드려요!',          'APPLIED',  NULL, NOW() - INTERVAL 30 HOUR),
(1, 11, FALSE, '분위기 좋은 모임 기대할게요.',                 'APPLIED',  NULL, NOW() - INTERVAL 20 HOUR),
(1, 4,  FALSE, '하린님 모임이라 믿고 신청해요!',               'ACCEPTED', NOW() - INTERVAL 30 HOUR, NOW() - INTERVAL 44 HOUR),
(1, 8,  FALSE, '판교에서 퇴근하고 갈게요~',                    'APPLIED',  NULL, NOW() - INTERVAL 10 HOUR),
(2, 13, FALSE, '전시 좋아합니다! 이야기 잘 통할 것 같아요.',   'APPLIED',  NULL, NOW() - INTERVAL 12 HOUR),
(2, 15, FALSE, '제주에서 올라갈 예정이에요.',                  'REJECTED', NOW() - INTERVAL 6 HOUR, NOW() - INTERVAL 20 HOUR),
(3, 6,  FALSE, '보드게임 완전 좋아해요!',                      'ACCEPTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 3 DAY),
(3, 10, FALSE, '룰 몰라도 괜찮죠?',                            'APPLIED',  NULL, NOW() - INTERVAL 2 DAY),
(3, 17, FALSE, '할리갈리 자신 있습니다.',                      'APPLIED',  NULL, NOW() - INTERVAL 1 DAY),
(4, 21, FALSE, '판교 근무 중입니다!',                          'APPLIED',  NULL, NOW() - INTERVAL 3 DAY),
(4, 24, FALSE, '맛집 추천 많이 해드릴게요.',                   'APPLIED',  NULL, NOW() - INTERVAL 2 DAY),
(6, 3,  FALSE, '전시 보는 거 좋아합니다. 신청해요!',           'APPLIED',  NULL, NOW() - INTERVAL 1 DAY),
(6, 12, FALSE, '현대미술 좋아해요.',                           'APPLIED',  NULL, NOW() - INTERVAL 2 DAY),
(9, 23, FALSE, '오름 가보고 싶었어요!',                        'APPLIED',  NULL, NOW() - INTERVAL 2 DAY),
(11, 19, FALSE, '노포 좋아합니다.',                            'APPLIED',  NULL, NOW() - INTERVAL 3 DAY),
(11, 21, FALSE, '을지로 자주 가요!',                           'ACCEPTED', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 3 DAY),
(11, 22, FALSE, '맛집 투어 좋아요.',                           'ACCEPTED', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 3 DAY),
(11, 26, FALSE, '부산에서 올라가요~',                          'APPLIED',  NULL, NOW() - INTERVAL 2 DAY),
(12, 3,  FALSE, '야구 좋아합니다! 응원팀 같으면 좋겠네요.',    'ACCEPTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 4 DAY),
(12, 9,  FALSE, '직관 가보고 싶었어요.',                       'ACCEPTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 4 DAY),
(12, 6,  FALSE, '치킨 먹으면서 응원해요!',                     'ACCEPTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 4 DAY),
(12, 20, FALSE, '응원 단장 자신 있습니다.',                    'ACCEPTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 4 DAY),
(12, 25, FALSE, '야구 룰 잘 알아요.',                          'REJECTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 4 DAY),
(13, 3,  FALSE, '브런치 좋아요!',                              'ACCEPTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 5 DAY),
(13, 5,  FALSE, '연남동 자주 가요.',                           'ACCEPTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 5 DAY),
(13, 4,  FALSE, '카페 추천해드릴게요.',                        'ACCEPTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 5 DAY),
(13, 6,  FALSE, '맛집이라면 무조건!',                          'ACCEPTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 5 DAY),
(13, 7,  FALSE, '시간 되면 갈게요.',                           'REJECTED', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 5 DAY),
(14, 17, FALSE, '루프탑 좋아요!',                              'CANCELLED', NULL, NOW() - INTERVAL 5 DAY);

-- ---------------------------------------------------------------------
-- comments : 대댓글은 1단계만 (CommentService 규칙)
--   3, 7번은 광고왕(27)의 스팸 댓글 -> 신고 대상
-- ---------------------------------------------------------------------
INSERT INTO comments (comment_id, post_id, member_id, parent_id, content, created_at) VALUES
(1,  2,  13, NULL, '혹시 몇 시쯤 생각하고 계세요?',                       NOW() - INTERVAL 20 HOUR),
(2,  2,  4,  1,    '오후 2시쯤 생각하고 있어요!',                         NOW() - INTERVAL 19 HOUR),
(3,  2,  27, NULL, '★하루 30만원 부업 보장★ 프로필 링크 확인하세요',      NOW() - INTERVAL 15 HOUR),
(4,  2,  17, NULL, '분위기 좋아 보이네요 ㅎㅎ',                           NOW() - INTERVAL 10 HOUR),
(5,  1,  9,  NULL, '와인 초보도 괜찮을까요?',                             NOW() - INTERVAL 30 HOUR),
(6,  1,  2,  5,    '그럼요! 저도 처음엔 초보였어요 ㅎㅎ',                 NOW() - INTERVAL 29 HOUR),
(7,  1,  27, NULL, '고수익 재테크 정보 공유합니다. DM 주세요',            NOW() - INTERVAL 25 HOUR),
(8,  3,  6,  NULL, '보드게임 뭐 할 예정이에요?',                          NOW() - INTERVAL 2 DAY),
(9,  3,  5,  8,    '다빈치코드, 할리갈리, 스플렌더 준비해둘게요!',        NOW() - INTERVAL 2 DAY),
(10, 13, 3,  NULL, '다들 반가워요! 내일 봬요 🙌',                          NOW() - INTERVAL 20 HOUR),
(11, 12, 20, NULL, '응원도구 챙겨갈게요!',                                NOW() - INTERVAL 2 DAY),
(12, 6,  19, NULL, '이번 전시 정말 좋다던데 기대돼요.',                   NOW() - INTERVAL 3 DAY);

-- ---------------------------------------------------------------------
-- post_likes
-- ---------------------------------------------------------------------
INSERT INTO post_likes (post_id, member_id, created_at) VALUES
(1, 3, NOW() - INTERVAL 1 DAY), (1, 5, NOW() - INTERVAL 1 DAY), (1, 9, NOW() - INTERVAL 1 DAY), (1, 12, NOW() - INTERVAL 20 HOUR),
(2, 5, NOW() - INTERVAL 20 HOUR), (2, 13, NOW() - INTERVAL 18 HOUR), (2, 17, NOW() - INTERVAL 10 HOUR), (2, 21, NOW() - INTERVAL 8 HOUR), (2, 23, NOW() - INTERVAL 5 HOUR),
(3, 6, NOW() - INTERVAL 2 DAY), (3, 10, NOW() - INTERVAL 2 DAY),
(6, 4, NOW() - INTERVAL 3 DAY), (6, 19, NOW() - INTERVAL 3 DAY),
(9, 7, NOW() - INTERVAL 2 DAY),
(12, 3, NOW() - INTERVAL 3 DAY), (12, 20, NOW() - INTERVAL 3 DAY),
(13, 4, NOW() - INTERVAL 4 DAY), (13, 6, NOW() - INTERVAL 4 DAY);

-- ---------------------------------------------------------------------
-- chat : 1번 방 = 13번 글 GROUP (host·user 함께 있음), 2번 방 = user ↔ 수아 DIRECT
--   12번 글 방은 넣지 않는다 -> 앱 기동 후 스케줄러(1분 주기)가 자동 생성
-- ---------------------------------------------------------------------
INSERT INTO chat_rooms (room_id, room_type, post_id, created_at) VALUES
(1, 'GROUP',  13,   NOW() - INTERVAL 23 HOUR),
(2, 'DIRECT', NULL, NOW() - INTERVAL 3 DAY);

INSERT INTO chat_messages (message_id, room_id, sender_id, message_type, content, created_at) VALUES
(1,  1, 2, 'SYSTEM', '채팅방이 생성되었습니다.',                               NOW() - INTERVAL 23 HOUR),
(2,  1, 2, 'TEXT',   '다들 반가워요! 내일 연남동 브런치 모임 주선자 하린이에요 😊', NOW() - INTERVAL 22 HOUR),
(3,  1, 3, 'TEXT',   '안녕하세요 민준입니다! 기대돼요',                        NOW() - INTERVAL 22 HOUR + INTERVAL 3 MINUTE),
(4,  1, 4, 'TEXT',   '지우예요~ 잘 부탁드려요!',                               NOW() - INTERVAL 22 HOUR + INTERVAL 5 MINUTE),
(5,  1, 5, 'TEXT',   '서준입니다. 몇 시에 만나요?',                            NOW() - INTERVAL 21 HOUR),
(6,  1, 2, 'TEXT',   '11시에 경의선숲길 입구에서 만나요!',                     NOW() - INTERVAL 21 HOUR + INTERVAL 2 MINUTE),
(7,  1, 6, 'TEXT',   '유나예요! 저 브런치집 미리 찾아봤어요 ㅎㅎ',             NOW() - INTERVAL 20 HOUR),
(8,  1, 6, 'TEXT',   '팬케이크 맛집이라는데 웨이팅이 좀 있대요',              NOW() - INTERVAL 20 HOUR + INTERVAL 1 MINUTE),
(9,  1, 2, 'TEXT',   '제가 예약해둘게요!',                                     NOW() - INTERVAL 19 HOUR),
(10, 1, 3, 'TEXT',   '감사합니다 👍',                                          NOW() - INTERVAL 19 HOUR + INTERVAL 2 MINUTE),
(11, 1, 4, 'TEXT',   '끝나고 근처 카페도 가요!',                               NOW() - INTERVAL 18 HOUR),
(12, 1, 5, 'TEXT',   '좋아요 ㅎㅎ',                                            NOW() - INTERVAL 18 HOUR + INTERVAL 1 MINUTE),
(13, 1, 2, 'TEXT',   '예약 완료했어요! 4인 + 저까지 5명이에요',               NOW() - INTERVAL 3 HOUR),
(14, 1, 6, 'TEXT',   '최고예요 하린님 ❤️',                                     NOW() - INTERVAL 2 HOUR),
(15, 1, 4, 'TEXT',   '내일 봬요~',                                             NOW() - INTERVAL 1 HOUR),
(16, 2, 8, 'TEXT',   '민준님 지난번 모임 즐거웠어요!',                         NOW() - INTERVAL 3 DAY),
(17, 2, 3, 'TEXT',   '저도요! 다음에 또 같이 가요',                            NOW() - INTERVAL 3 DAY + INTERVAL 10 MINUTE),
(18, 2, 8, 'TEXT',   '판교 맛집 모임 열 건데 오실래요?',                       NOW() - INTERVAL 2 DAY),
(19, 2, 3, 'TEXT',   '좋아요! 글 올라오면 신청할게요',                         NOW() - INTERVAL 2 DAY + INTERVAL 5 MINUTE),
(20, 2, 8, 'TEXT',   '4번 글로 올렸어요 ㅎㅎ',                                 NOW() - INTERVAL 1 DAY);

-- user(3)는 1번 방에서 13~15번을 아직 안 읽은 상태
INSERT INTO chat_room_members (room_id, member_id, last_read_message_id, joined_at) VALUES
(1, 2, 15, NOW() - INTERVAL 23 HOUR),
(1, 3, 12, NOW() - INTERVAL 23 HOUR),
(1, 5, 15, NOW() - INTERVAL 23 HOUR),
(1, 4, 15, NOW() - INTERVAL 23 HOUR),
(1, 6, 15, NOW() - INTERVAL 23 HOUR),
(2, 3, 19, NOW() - INTERVAL 3 DAY),
(2, 8, 20, NOW() - INTERVAL 3 DAY);

-- ---------------------------------------------------------------------
-- reports (12) : RECEIVED 7 / RESOLVED 3 / REJECTED 2
--   reason 은 report.html 라디오 값과 동일
--   1번 : user(3)가 이미 신고한 댓글 -> 다시 신고하면 "이미 신고한 대상입니다"
-- ---------------------------------------------------------------------
INSERT INTO reports (report_id, reporter_id, reported_member_id, target_type, target_id, reason, detail, status, handler_id, handled_at, created_at) VALUES
(1,  3,  27, 'COMMENT', '3',  '스팸·홍보',          '게시글마다 부업 광고 댓글을 달고 있어요.',          'RECEIVED', NULL, NULL, NOW() - INTERVAL 14 HOUR),
(2,  13, 27, 'COMMENT', '3',  '스팸·홍보',          NULL,                                                'RECEIVED', NULL, NULL, NOW() - INTERVAL 12 HOUR),
(3,  9,  27, 'COMMENT', '7',  '스팸·홍보',          '재테크 DM 유도 댓글입니다.',                        'RECEIVED', NULL, NULL, NOW() - INTERVAL 24 HOUR),
(4,  2,  27, 'PROFILE', '27', '사기·금전 요구',     '프로필에 외부 링크로 금전을 요구합니다.',           'RECEIVED', NULL, NULL, NOW() - INTERVAL 8 HOUR),
(5,  6,  11, 'TALK',    '2',  '욕설·비방',          '1:1 대화에서 불쾌한 표현을 했어요.',                'RECEIVED', NULL, NULL, NOW() - INTERVAL 6 HOUR),
(6,  20, 19, 'PROFILE', '19', '사칭·허위 정보',     '프로필 사진이 연예인 사진 같아요.',                 'RECEIVED', NULL, NULL, NOW() - INTERVAL 4 HOUR),
(7,  12, 15, 'POST',    '9',  '기타',               '모임 장소 설명이 실제와 달라요.',                   'RECEIVED', NULL, NULL, NOW() - INTERVAL 2 HOUR),
(8,  4,  7,  'PROFILE', '7',  '음란·선정적인 내용', '자기소개에 부적절한 문구가 있었습니다.',            'RESOLVED', 1, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 4 DAY),
(9,  10, 23, 'PROFILE', '23', '욕설·비방',          NULL,                                                'RESOLVED', 1, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 3 DAY),
(10, 22, 25, 'PROFILE', '25', '사칭·허위 정보',     '직업을 허위로 기재했어요.',                         'RESOLVED', 1, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 2 DAY),
(11, 16, 17, 'PROFILE', '17', '기타',               '그냥 마음에 안 들어요.',                            'REJECTED', 1, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 3 DAY),
(12, 18, 13, 'COMMENT', '1',  '욕설·비방',          NULL,                                                'REJECTED', 1, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY);

INSERT INTO member_restrictions (member_id, restriction_type, report_id, admin_id, reason, start_at, end_at, created_at) VALUES
(7,  'WARNING', 8, 1, '부적절한 프로필 문구 - 경고 1회', NOW() - INTERVAL 3 DAY, NULL, NOW() - INTERVAL 3 DAY),
(23, 'WARNING', 9, 1, '비방성 프로필 - 경고 1회',        NOW() - INTERVAL 2 DAY, NULL, NOW() - INTERVAL 2 DAY);

-- ---------------------------------------------------------------------
-- subscription_plans (결제 화면은 아직 없어 플랜만 넣는다)
-- ---------------------------------------------------------------------
INSERT INTO subscription_plans (plan_id, plan_type, name, price, duration_days, description, is_active) VALUES
(1, 'BASIC', '베이직 30일',  9900,  30, '모임 신청 무제한 + 프로필 상단 노출', TRUE),
(2, 'HOST',  '주선자 30일', 19900, 30, '모임 개설 무제한 + 주선자 배지',       TRUE);
