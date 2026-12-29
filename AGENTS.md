# 개발 규칙

1. Minecraft 1.20.1 Forge 유지. Java 17. 사용자 요청 없이 버전/모드 ID/핵심 목표 변경 금지.
2. NEXT_TASK.md, TRACKER.md, ROADMAP.md, ARCHITECTURE.md, DESIGN_SYSTEM.md를 읽고 git 상태를 확인한 다음 작은 작업 하나만 진행.
3. 서버에서 실제 게임 로직·소비·보상·저장 검증. 클라이언트는 렌더링 및 입력만; 패킷 입력 검증. 싱글플레이에서도 통합 서버를 기준으로 한다.
4. 데이터 버전·마이그레이션·사망/차원 이동/재접속 보존을 검증. 원본 월드, 기존 프로젝트 파일 삭제 및 강제 푸시 금지.
5. 고유 ID 유지, Forge 태그/레지스트리/데이터팩 활용. 인게임 연결되지 않은 더미, 단순 색변경 복제를 완료로 계산하지 않는다.
6. 리소스는 라이선스 확인 후 ASSET_REGISTRY에 기록. 사용하지 않은 그림, 모델, 사운드를 완료 처리하지 않는다. UI는 한글·해상도·GUI 스케일 대응.
7. 빌드, 관련 테스트, 가능한 인게임 검증 후 상태 기록. 테스트하지 못하면 명시한다. TRACKER, NEXT_TASK, CHANGELOG, TEST_REPORT를 갱신한다.
8. TODO / IN_PROGRESS / PARTIAL / IMPLEMENTED / TESTED / BLOCKED / NEEDS_FIX 사용. 정상 빌드 전 TESTED 금지. 작은 검증 단위 커밋.
9. 외부 모드와 호환성을 확인하고 라이브러리 버전을 고정. 플레이 중 유료 API 또는 인터넷 필수 금지.
