#!/bin/bash

# [추가] 명령어가 실행되기 전에 해당 명령어를 출력함 (디버깅 모드)
# set -x

# [추가] 색상 정의 (가독성용)
GREEN='\033[0;32m'
NC='\033[0m' # No Color

echo -e "${GREEN}>>> 1. 테스트 코드 자동 생성 시작...${NC}"

SCRIPT_DIR=$(cd "$(dirname "$0")" && pwd)
SOURCE_FILE=$1
RULE_FILE="$SCRIPT_DIR/test-rules.md"

# 1. 경로 치환: src/main을 src/test로 바꿈
# ${변수/찾을문자열/바꿀문자열} 문법 사용
TARGET_PATH=${SOURCE_FILE/src\/main/src\/test}

# 2. 파일명 생성: .java를 잘라내고 Test.java를 붙임
OUTPUT_FILE="${TARGET_PATH%.java}Test.java"

# 3. 디렉터리 자동 생성
# dirname으로 파일명을 제외한 경로만 추출하여 생성 (-p는 중간 경로까지 다 만듦)
TARGET_DIR=$(dirname "$OUTPUT_FILE")
mkdir -p "$TARGET_DIR"

echo "전송 중: $SOURCE_FILE"
echo "생성 위치: $OUTPUT_FILE"

# 4. Gemini 실행 및 저장
# 실행: sed를 사용하여 ``` 로 시작하는 라인을 모두 삭제
cat "$RULE_FILE" "$SOURCE_FILE" | gemini | sed '/^```/d' > "$OUTPUT_FILE"

echo -e "${GREEN}>>> 완료! $OUTPUT_FILE 파일이 생성되었습니다.${NC}"

# [테스트 실행 로직 추가]
echo "2. 테스트 실행 준비: $CLASS_NAME"

if [ -f "./gradlew" ]; then
    echo ">>> Gradle 발견: 테스트를 실행합니다..."
    ./gradlew test --tests "$CLASS_NAME"
elif [ -f "./mvnw" ]; then
    echo ">>> Maven 발견: 테스트를 실행합니다..."
    ./mvnw test -Dtest="$CLASS_NAME"
else
    echo "❌ 오류: gradlew 또는 mvnw 파일을 찾을 수 없어 테스트를 실행하지 못했습니다."
    exit 1
fi

# [결과 확인]
if [ $? -eq 0 ]; then
    echo -e "\n✅ 테스트 성공!"
else
    echo -e "\n❌ 테스트 실패! 생성된 코드를 확인하세요: $OUTPUT_FILE"
fi