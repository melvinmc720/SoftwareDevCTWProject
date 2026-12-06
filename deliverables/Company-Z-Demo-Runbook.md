# Company Z EMS demo

Record a single **8½-minute MP4** with the application visible, a webcam tile, and live narration. Assign the segments to your teammates before recording. Share the console and use the seeded development database. The script needs no slides.

## Before recording

- On Codex Cloud, run `/workspace/ems-cloud/ems test` and confirm **11 passed, 0 failed**. Then launch `/workspace/ems-cloud/ems run`. For a local recording, use the Java 21 build in the project README and the same SQL seed.
- Confirm that the console says `Connected to database`. Increase the terminal font so the prompts can be read on playback. Use demo accounts and sample data.
- Assign speaker transitions at 2:45 and 5:15. Start screen, microphone, and webcam capture before the introduction. The hosted database password is unnecessary for this demo.

## Continuous recording

| Time | Console action | Explain while demonstrating |
| --- | --- | --- |
| 0:00–0:40 | Introduce Company Z, then sign in as `admin` with sample password `Admin@123`. | Show the HR menu and describe what the two roles can do. |
| 0:40–2:45 | Choose **2 Add new employee**. Enter the sample fields below. Read the generated ID aloud and keep it for later prompts. | MySQL assigns the ID. The city and street can be shared with another employee. The division and job title are saved with the employee. |
| 2:45–4:00 | Choose **1 Search employee**. Enter the new ID, press Enter for the other filters, then repeat the ID to edit. Change mobile to `404-555-0199` and press Enter for every other field. | Show the search match and the `Employee updated` feedback. Explain how Enter preserves current values. |
| 4:00–5:15 | Choose **3 Delete employee** with the new ID. Show the updated mobile and enter **N**. Repeat the operation with **Y**. Search for the same ID at the delete prompt again. | Show cancellation, confirmation, and the resulting no-match message. |
| 5:15–6:55 | Choose **6** and enter employee ID **1**. Choose **7** and then **8**, entering **2026-11** each time. | Show gross, deductions and net in pay history. Explain the gross totals by job title and division. |
| 6:55–8:20 | Log out with **0**. Sign in as `jsmith` with sample password `Pass@123`. Choose **1** with ID **1**, repeat with ID **2**, then choose **2**. | Show that the employee can see their own personal data and pay statements. Show the generic no-match message for ID 2. |
| 8:20–8:35 | Log out with **0**, then type `exit`. | Summarize the features demonstrated and end the recording. |

## Add form sample data

Enter these values in order. Choose division **1** and job title **1** after the corresponding lists.

| Field | Value |
| --- | --- |
| First and last name | `Demo`, `Employee` |
| Email and SSN | `demo@example.test`, `900-00-0098` |
| DOB and hire date | `1995-03-15`, `2026-12-06` |
| Salary and mobile | `51000`, `404-555-0190` |
| Emergency contact and phone | `Demo Contact`, `404-555-0191` |
| Street, city, state and ZIP | `101 Peachtree St NE`, `Atlanta`, `GA`, `30303` |

Play back the MP4 before submission. Check that it is one continuous recording between 7 and 10 minutes, the presenters can be seen and heard, and the generated ID and report results are legible.
