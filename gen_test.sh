#!/bin/bash

# [설정] 색상 및 디버깅
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${GREEN}>>> 1. 환경 설정 및 경로 분석${NC}"

# 1. 경로 및 파일 설정
SCRIPT_DIR=$(cd "$(dirname "$0")" && pwd)
SOURCE_FILE=$1
RULE_FILE="$SCRIPT_DIR/test-rules.md"

if [ -z "$SOURCE_FILE" ]; then
    echo -e "${RED}❌ 오류: 대상 소스 파일 경로를 입력해주세요.${NC}"
    exit 1
fi

# 2. 출력 경로 및 클래스명 계산
TARGET_PATH=${SOURCE_FILE/src\/main/src\/test}
OUTPUT_FILE="${TARGET_PATH%.java}Test.java"
CLASS_NAME=$(basename "$OUTPUT_FILE" .java)
TARGET_DIR=$(dirname "$OUTPUT_FILE")
BACKUP_FILE="${OUTPUT_FILE}.bak"

echo "대상 소스: $SOURCE_FILE"
echo "생성 위치: $OUTPUT_FILE"
echo "클래스명: $CLASS_NAME"

# 3. 기존 테스트 파일 처리
EXISTING_CONTEXT=""
if [ -f "$OUTPUT_FILE" ]; then
    echo -e "${YELLOW}⚠️ 기존 테스트 발견: 백업을 생성합니다.${NC}"
    cp "$OUTPUT_FILE" "$BACKUP_FILE"
    EXISTING_CONTEXT="
### Existing Test Code (이 코드를 참고하여 중복 없이 업데이트하세요)
$(cat "$OUTPUT_FILE")
"
fi

echo -e "\n${GREEN}>>> 2. Gemini CLI를 통한 코드 생성 및 정제${NC}"
mkdir -p "$TARGET_DIR"

# 규칙 + 기존코드 + 소스코드를 합쳐서 전달 후 '파일 정화'
(
  cat "$RULE_FILE"
  echo "$EXISTING_CONTEXT"
  echo -e "\n### Source Code to Test\n"
  cat "$SOURCE_FILE"
) | gemini > "$OUTPUT_FILE"

# [핵심 수정] 마크다운 코드 블록 기호(```) 및 언어 명시(java) 제거
# 1. ```java 또는 ``` 로 시작하는 줄 삭제
# 2. 줄 끝에 남은 ``` 제거
sed -i -e '/^```/d' -e 's/```//g' "$OUTPUT_FILE"

echo "✅ 파일 생성 및 코드 블록 정제 완료!"

echo -e "\n${GREEN}>>> 3. 빌드 도구 기반 테스트 실행${NC}"

run_test() {
    if [ -f "./gradlew" ]; then
        echo "🚀 Gradle 실행: ./gradlew test --tests $CLASS_NAME"
        ./gradlew test --tests "$CLASS_NAME"
        return $?
    elif [ -f "./mvnw" ]; then
        echo "🚀 Maven 실행: ./mvnw test -Dtest=$CLASS_NAME"
        ./mvnw test -Dtest="$CLASS_NAME"
        return $?
    else
        echo -e "${YELLOW}⚠️ 빌드 도구를 찾을 수 없어 실행을 스킵합니다.${NC}"
        return 0
    fi
}

run_test
TEST_RESULT=$?

# 4. 결과 리포트 및 후처리
if [ $TEST_RESULT -eq 0 ]; then
    echo -e "\n${GREEN}✨ 테스트 성공! .bak 파일을 삭제합니다.${NC}"
    [ -f "$BACKUP_FILE" ] && rm "$BACKUP_FILE"
else
    echo -e "\n${RED}❌ 테스트 실패! 원본 복구가 필요하면 mv $BACKUP_FILE $OUTPUT_FILE 를 실행하세요.${NC}"
    exit 1
fi
