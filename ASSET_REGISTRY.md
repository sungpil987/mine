# 에셋 등록부

외부에서 다운로드한 아트 없음. 자체 코드 생성 픽셀 PNG 및 기본 Minecraft 렌더러/모델 부모/기존 사운드 사용.
| ID | 대상 | 파일 경로 | 출처/라이선스 | 적용 상태 |
|---|---|---|---|---|
| ASSET-001 | 한글/영문 진단 메시지 | src/main/resources/assets/mine_rpg/lang/ | 프로젝트 자체 작성 | 코드 연결, 인게임 미검증 |
| ASSET-002 | GUI 패널/프레임/아이콘 | 미정 | 미정 | TODO |
| ASSET-003 | 초기 광물/무기/몬스터 | assets/mine_rpg/textures/block, item, entity 및 models | 프로젝트 자체 작성, 원본 픽셀 PNG 11개 및 모델 정의 | 코드/리소스 연결, CI/실기 미검증 |
| ASSET-004 | 보스 모델/애니메이션/사운드 | 미정 | 미정 | TODO |

- 블록 PNG 2개 16×16, 아이템 PNG 8개 16×16, 엔티티 PNG 1개 64×64. 별도 외부 그림·폰트 미사용. 서리 망령은 vanilla HumanoidModel 기반에 자체 얼음 왕관 큐브 및 텍스처. 기본 모델 부모 및 Stray 사운드는 런타임 게임 제공 리소스 참조(원본 파일 복제 없음).
