# Student Performance Analytics Tool

## Chalane ka tarika
1. JDK 17+ aur MySQL Server install hona chahiye.
2. MySQL Connector/J (`mysql-connector-j-x.x.x.jar`) download karke `lib` folder mein daalo.
3. `db.properties` mein apna MySQL password likho.
4. Windows PowerShell: `StudentApp` folder mein `.\run.bat` chalao. Linux/Mac: `./run.sh`

Database `student_db` aur tables apne aap ban jate hain.
Purana data laana ho to `student_data.dat` ko `data` folder mein daal kar "Restore" option chalao.

## Folder structure (samjhane ka order)
| Folder (package) | Kaam | Syllabus topic |
|---|---|---|
| `app` | Program start | - |
| `model` | Student ka data aur grade | OOP, Collections |
| `db` | Connection, tables | DriverManager, URL, Statement |
| `dao` | Saari SQL (CRUD) | PreparedStatement, ResultSet, Generics |
| `service` | Rankings, analytics | Lambda, method reference, wildcard |
| `fileio` | CSV, backup, report, text file | Byte/char streams, StreamTokenizer |
| `concurrency` | Saari reports threads se | wait/notifyAll, producer-consumer |
| `ui` | Menu | Functional interface |
| `util` | Input, validation | Generic bounded method |

## Data flow
User -> `ui` -> `dao` -> MySQL, aur wapas `Student` object ban kar -> `service` / `fileio`

## Database design
- `students(id PK, name)`
- `marks(student_id FK, subject, marks)`, primary key (student_id, subject)

Ek student ke kai subjects hote hain (one-to-many), isliye do tables.

## Viva ke liye
- **PreparedStatement kyu?** Value alag bind hoti hai, SQL injection nahi hota.
- **Transaction kyu?** Student aur marks dono save hon, ya dono nahi.
- **`while` ke andar `wait()` kyu?** Jagne ke baad condition dobara check karni padti hai.
- **Stream API kyu nahi?** Jaan-boojh kar chhoda hai; loops aur lambdas use kiye hain.
