#!/usr/bin/env bash
# =============================================================
#  Script tu dong: tao GitHub repo, commit code, tao issues,
#  giai quyet tung issue voi commit rieng.
#  Chay: bash setup_github.sh <GITHUB_TOKEN> <GITHUB_USERNAME>
# =============================================================
set -e

TOKEN="$1"
USERNAME="$2"
REPO="student-manager"
API="https://api.github.com"

if [[ -z "$TOKEN" || -z "$USERNAME" ]]; then
  echo "Usage: bash setup_github.sh <TOKEN> <USERNAME>"
  exit 1
fi

AUTH=(-H "Authorization: token $TOKEN" -H "Accept: application/vnd.github.v3+json")

echo ""
echo "========================================="
echo " BUOC 1: Tao GitHub repo '$REPO'"
echo "========================================="
curl -s -X POST "${AUTH[@]}" "$API/user/repos" \
  -d "{\"name\":\"$REPO\",\"description\":\"Student grade manager - Java demo with JUnit tests\",\"private\":false}" \
  | python3 -c "import sys,json; d=json.load(sys.stdin); print('Repo URL:', d.get('html_url','ERROR'))"

echo ""
echo "========================================="
echo " BUOC 2: Khoi tao git va commit ban dau"
echo "========================================="
cd "$(dirname "$0")"

git init
git config user.email "${USERNAME}@users.noreply.github.com"
git config user.name "$USERNAME"

cat > .gitignore << 'GITEOF'
target/
out/
*.class
.idea/
*.iml
GITEOF

git add .
git commit -m "feat: add StudentManager - chuong trinh quan ly diem hoc sinh

- Vong lap for-each va for de tinh trung binh, tim top, dem hoc sinh dat
- Lenh re nhanh trong classify() phan loai Xuat sac / Kha / Trung binh / Yeu
- Lenh re nhanh trong addStudent() kiem tra dau vao hop le"

git branch -M main
git remote add origin "https://${USERNAME}:${TOKEN}@github.com/${USERNAME}/${REPO}.git"
git push -u origin main
echo "Commit 1 - DONE"

echo ""
echo "========================================="
echo " BUOC 3: Tao Issue #1 - Statement Coverage"
echo "========================================="
ISSUE1=$(curl -s -X POST "${AUTH[@]}" "$API/repos/$USERNAME/$REPO/issues" \
  -d '{
    "title": "Viet ca kiem thu JUnit bao phu tat ca cac LENH (Statement Coverage)",
    "body": "## Mo ta\nViet cac ca kiem thu JUnit 4 de bao phu tat ca cac **lenh (statement)** trong `StudentManager.java`.\n\n## Pham vi\n- `addStudent()`: kiem thu ca lenh hop le va ca lenh nem ngoai le\n- `classify()`: kiem thu tat ca 4 nhanh xep loai\n- `calculateAverage()`: kiem thu ca danh sach rong va co phan tu\n- `getTopStudent()`: kiem thu ca danh sach rong va co nhieu hoc sinh\n- `countPassing()`: kiem thu ca danh sach rong va hon hop\n\n## File\n`src/test/java/com/example/StudentManagerStatementTest.java`\n\n## Dinh nghia hoan thanh\nMoi lenh trong source code duoc thuc thi it nhat mot lan boi test suite."
  }' | python3 -c "import sys,json; d=json.load(sys.stdin); print(d.get('number','?'))")
echo "Issue #$ISSUE1 da duoc tao"

echo ""
echo "========================================="
echo " BUOC 4: Tao Issue #2 - Path Coverage"
echo "========================================="
ISSUE2=$(curl -s -X POST "${AUTH[@]}" "$API/repos/$USERNAME/$REPO/issues" \
  -d '{
    "title": "Viet ca kiem thu JUnit bao phu tat ca cac DUONG DI (Path Coverage)",
    "body": "## Mo ta\nViet cac ca kiem thu JUnit 4 de bao phu tat ca **duong di (path)** co the trong `StudentManager.java`.\n\n## Phan tich duong di\n\n### `classify(score)` — 4 duong di\n- P1: score >= 9.0 → Xuat sac\n- P2: 7.0 <= score < 9.0 → Kha\n- P3: 5.0 <= score < 7.0 → Trung binh\n- P4: score < 5.0 → Yeu\n\n### `calculateAverage()` — 2 duong di\n- P1: danh sach rong → tra 0.0 ngay\n- P2: co hoc sinh → vong lap chay, tinh trung binh\n\n### `getTopStudent()` — 4 duong di\n- P1: rong → null\n- P2: 1 hoc sinh → vong lap khong chay\n- P3: nhieu hoc sinh, top thay doi\n- P4: nhieu hoc sinh, top khong thay doi\n\n### `countPassing()` — 4 duong di\n- P1: rong\n- P2: tat ca dat\n- P3: tat ca rot\n- P4: hon hop\n\n### `addStudent()` — 5 duong di\n- P1-P4: cac truong hop ngoai le\n- P5: hop le\n\n## File\n`src/test/java/com/example/StudentManagerPathTest.java`"
  }' | python3 -c "import sys,json; d=json.load(sys.stdin); print(d.get('number','?'))")
echo "Issue #$ISSUE2 da duoc tao"

echo ""
echo "========================================="
echo " BUOC 5: Giai quyet Issue #$ISSUE1 - Statement Coverage"
echo "========================================="
git add src/test/java/com/example/StudentManagerStatementTest.java
git commit -m "test: them ca kiem thu Statement Coverage - giai quyet issue #$ISSUE1

- testAddStudent_valid: kiem thu them hoc sinh hop le
- testAddStudent_nullName/emptyName: kiem thu ten rong / null
- testAddStudent_scoreTooLow/High: kiem thu diem ngoai gioi han
- testClassify_XuatSac/Kha/TrungBinh/Yeu: kiem thu 4 nhanh xep loai
- testCalculateAverage_empty/withStudents: kiem thu trung binh
- testGetTopStudent_empty/withStudents: kiem thu tim top
- testCountPassing_empty/mixed: kiem thu dem hoc sinh dat
- testStudentToString: kiem thu phuong thuc toString

Closes #$ISSUE1"
git push origin main
echo "Commit 2 (Statement Coverage) - DONE"

echo ""
echo "========================================="
echo " BUOC 6: Giai quyet Issue #$ISSUE2 - Path Coverage"
echo "========================================="
git add src/test/java/com/example/StudentManagerPathTest.java
git commit -m "test: them ca kiem thu Path Coverage - giai quyet issue #$ISSUE2

classify() - 4 duong di:
  - P1: score >= 9.0 (bien 9.0 va 10.0)
  - P2: 7.0 <= score < 9.0 (bien 7.0 va 8.99)
  - P3: 5.0 <= score < 7.0 (bien 5.0 va 6.99)
  - P4: score < 5.0 (bien 4.99 va 0.0)

calculateAverage() - 2 duong di:
  - P1: danh sach rong
  - P2: 1 hoc sinh / nhieu hoc sinh

getTopStudent() - 4 duong di:
  - P1: rong, P2: 1 hoc sinh
  - P3: top o cuoi, P4: top o dau

countPassing() - 4 duong di:
  - P1: rong, P2: tat ca dat, P3: tat ca rot, P4: hon hop

addStudent() - 5 duong di:
  - P1: null, P2: blank, P3: am, P4: >10, P5: hop le

Closes #$ISSUE2"
git push origin main
echo "Commit 3 (Path Coverage) - DONE"

echo ""
echo "========================================="
echo " XONG! Ket qua:"
echo "========================================="
echo "  Repo   : https://github.com/$USERNAME/$REPO"
echo "  Issue 1: https://github.com/$USERNAME/$REPO/issues/$ISSUE1  (Statement Coverage)"
echo "  Issue 2: https://github.com/$USERNAME/$REPO/issues/$ISSUE2  (Path Coverage)"
echo ""
echo "Tong cong 3 commits:"
git log --oneline
