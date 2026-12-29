Muay Fight - Minecraft 1.20.1 Forge

วิธี build เป็น .jar ด้วย GitHub
1. แตก zip
2. สมัคร/เข้า github.com แล้วกด New repository > Create repository
3. กด "uploading an existing file" ลากไฟล์และโฟลเดอร์ "ทั้งหมดข้างใน" (src, build.gradle, settings.gradle, gradle.properties) แล้ว Commit changes
4. โฟลเดอร์ .github เป็นโฟลเดอร์ซ่อน มักอัปไม่ติด (โดยเฉพาะมือถือ) ให้สร้างเอง:
   Add file > Create new file > ตั้งชื่อ .github/workflows/build.yml
   ก๊อปข้อความจาก build.yml.txt ไปวาง > Commit changes
5. ไปแท็บ Actions > Build mod > รอจนเป็นติ๊กเขียว (ถ้ายังไม่รัน กด Run workflow)
6. กดเข้าไปที่รอบนั้น เลื่อนลงล่างสุด Artifacts > โหลด muayfight-jar
7. แตก zip ที่โหลดมา จะได้ muayfight-9.0.0.jar ใส่ในโฟลเดอร์ mods (Forge 1.20.1 รุ่น 47.2.0 ขึ้นไป)

วิธีเล่น
- หยิบไอเทมจากแท็บ "มวยไฟต์" ในโหมดครีเอทีฟ หรือ /give @s muayfight:muaythai
  (jabs, roundhouse_kicks, gazelle_punch)
- ถือไว้แล้ว "คลิกซ้าย" ทีละครั้งต่อ 1 ท่า กดรัวระหว่างท่าได้ ระบบจะต่อท่าให้
- กด F5 เพื่อดูแอนิเมชัน

ปรับค่า: ดาเมจ/สตัน/คูลดาวน์ อยู่ใน Style.java (20 = 1 วินาที), ท่าทางอยู่ใน client/Poses.java

คำสั่งความสูง (ต้องเปิด cheats / เป็น OP)
  /muaythai height <ชื่อผู้เล่น> <1-20>   เช่น /muaythai height Steve 6
  /muaythai height <ชื่อผู้เล่น> 1.8      กลับเป็นตัวปกติ
  ระยะตี = ความสูง x 2 (ตัวปกติ 3 บล็อก)

/muaythai strikespeed <ชื่อผู้เล่น> <1-5>   1 = ช้า, ทุกขั้นเร็วขึ้น 2 เท่า (ค่าเริ่มต้น 2)
/muaythai durability <ชื่อผู้เล่น> <1-100>  จำนวนหลอดเลือด แสดง xN ข้างหัวใจ (โหมดเอาชีวิตรอด)

/muaythai knuckle <golden|silver|none> <ชื่อผู้เล่น>   สนับมือ 3 มิติ
แดช: ถือไอเทมของมอด แล้วกด W/A/S/D + Q (คูลดาวน์ 1 วินาที)  ปรับปุ่มได้ใน Controls
kurestyle: /give @s muayfight:kurestyle
สตัน: นับใหม่จาก hit ล่าสุด ไม่ทบเวลา
jawbreaker: /give @s muayfight:jawbreaker  (3 ดาเมจ, สตัน 2 วินาที, คูลดาวน์ 3 วินาที)
takewondostyle: /give @s muayfight:takewondostyle
