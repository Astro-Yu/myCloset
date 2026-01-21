#!/bin/bash

# [설정] 색상 및 디버깅
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'
# set -x # 흐름을 상세히 보고 싶으면 주석을 해제하세요.

echo -e "${GREEN}>>> 1. 환경 설정 및 경로 분석${NC}"

# 1. 경로 및 파일 설정
SCRIPT_DIR=$(cd "$(dirname "$0")" && pwd)
SOURCE_FILE=$1
RULE_FILE="$SCRIPT_DIR/test-rules.md"

if [ -z "$SOURCE_FILE" ]; then
    echo "❌ 오류: 대상 소스 파일 경로를 입력해주세요."
    exit 1
fi

# 2. 출력 경로 및 클래스명 계산
TARGET_PATH=${SOURCE_FILE/src\/main/src\/test}
OUTPUT_FILE="${TARGET_PATH%.java}Test.java"
CLASS_NAME=$(basename "$OUTPUT_FILE" .java) # 예: UserServiceTest
TARGET_DIR=$(dirname "$OUTPUT_FILE")

echo "대상 소스: $SOURCE_FILE"
echo "생성 위치: $OUTPUT_FILE"
echo "클래스명: $CLASS_NAME"

# 3. 기존 테스트 파일 처리 (Context Injection)
EXISTING_CONTEXT=""
if [ -f "$OUTPUT_FILE" ]; then
    echo -e "${YELLOW}⚠️ 기존 테스트 발견: 이를 참고하여 업데이트를 시도합니다.${NC}"
    cp "$OUTPUT_FILE" "${OUTPUT_FILE}.bak" # 백업 생성
    EXISTING_CONTEXT="
### Existing Test Code (이 코드를 참고하여 중복 없이 업데이트하세요)
$(cat "$OUTPUT_FILE")
"
fi

echo -e "\n${GREEN}>>> 2. Gemini CLI를 통한 코드 생성${NC}"
mkdir -p "$TARGET_DIR"

# 규칙 + 기존코드 + 소스코드를 합쳐서 전달
(
  cat "$RULE_FILE"
  echo "$EXISTING_CONTEXT"
  echo -e "\n### Source Code to Test\n"
  cat "$SOURCE_FILE"
) | gemini | sed '/^ \?```/d' > "$OUTPUT_FILE"

echo "✅ 파일 생성 완료!"

echo -e "\n${GREEN}>>> 3. 빌드 도구 기반 테스트 실행${NC}"

if [ -f "./gradlew" ]; then
    echo "🚀 Gradle 실행: ./gradlew test --tests $CLASS_NAME"
    ./gradlew test --tests "$CLASS_NAME"
elif [ -f "./mvnw" ]; then
    echo "🚀 Maven 실행: ./mvnw test -Dtest=$CLASS_NAME"
    ./mvnw test -Dtest="$CLASS_NAME"
else
    echo "❌ 빌드 도구(gradlew/mvnw)를 찾을 수 없어 실행을 스킵합니다."
    exit 0
fi

# 4. 결과 리포트
if [ $? -eq 0 ]; then
    echo -e "\n${GREEN}✨ 테스트 성공! (결과를 확인하고 .bak 파일을 삭제하세요)${NC}"
else
    echo -e "\n\033[0;31m❌ 테스트 실패! 생성된 코드를 수정하거나 다시 시도하세요.\033[0m"
fi