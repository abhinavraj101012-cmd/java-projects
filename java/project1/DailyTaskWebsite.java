
package project1;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.io.OutputStream;

public class DailyTaskWebsite {

    public static void main(String[] args) throws Exception {


        HttpServer server = HttpServer.create(
            new InetSocketAddress(8081), 0
        );

        server.createContext("/", exchange -> {

            String html = """
            <!DOCTYPE html>
            <html>
            <head>
                <title>My Daily Task Manager</title>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">

                <style>
                    * {
                        box-sizing: border-box;
                    }

                    body {
                        font-family: Arial, sans-serif;
                        background: #101827;
                        color: white;
                        margin: 0;
                        padding: 30px 15px;
                    }

                    .container {
                        max-width: 750px;
                        margin: auto;
                    }

                    h1 {
                        text-align: center;
                        color: #60a5fa;
                    }

                    .subtitle {
                        text-align: center;
                        color: #aaa;
                    }

                    .card {
                        background: #1e293b;
                        padding: 22px;
                        border-radius: 12px;
                        margin-top: 22px;
                    }

                    input {
                        width: 100%;
                        padding: 12px;
                        margin: 8px 0;
                        border: none;
                        border-radius: 7px;
                        background: #334155;
                        color: white;
                    }

                    button {
                        padding: 11px 16px;
                        border: none;
                        border-radius: 7px;
                        cursor: pointer;
                        font-weight: bold;
                        margin-top: 8px;
                    }

                    .add-btn {
                        background: #3b82f6;
                        color: white;
                        width: 100%;
                    }

                    .complete-btn {
                        background: #16a34a;
                        color: white;
                    }

                    .delete-btn {
                        background: #dc2626;
                        color: white;
                    }

                    .task {
                        background: #334155;
                        padding: 15px;
                        border-radius: 8px;
                        margin-top: 12px;
                        overflow-wrap: anywhere;
                    }

                    .task small {
                        display: block;
                        color: #cbd5e1;
                        margin-top: 8px;
                    }

                    .completed {
                        opacity: 0.6;
                        text-decoration: line-through;
                    }

                    .stats {
                        display: flex;
                        justify-content: space-around;
                        text-align: center;
                        gap: 10px;
                    }

                    .stat-number {
                        font-size: 28px;
                        color: #60a5fa;
                        font-weight: bold;
                    }

                    #reward {
                        display: none;
                        text-align: center;
                        background: #713f12;
                        padding: 20px;
                        border-radius: 10px;
                        margin-top: 20px;
                    }

                    #reward h2 {
                        color: #facc15;
                    }

                    .empty {
                        color: #aaa;
                        text-align: center;
                    }
                </style>
            </head>

            <body>

            <div class="container">

                <h1>My Daily Task Manager</h1>

                <p class="subtitle">
                    Stay focused. Complete your goals. Earn rewards.
                </p>

                <div class="card">

                    <h2>Your Progress</h2>

                    <div class="stats">

                        <div>
                            <div class="stat-number" id="total">0</div>
                            <p>Total Tasks</p>
                        </div>

                        <div>
                            <div class="stat-number" id="done">0</div>
                            <p>Completed</p>
                        </div>

                        <div>
                            <div class="stat-number" id="pending">0</div>
                            <p>Pending</p>
                        </div>

                    </div>

                </div>

                <div class="card">

                    <h2>Add a New Task</h2>

                    <input
                        type="text"
                        id="taskName"
                        placeholder="Enter your task..."
                    >

                    <label>Choose Date and Time:</label>

                    <input
                        type="datetime-local"
                        id="taskDate"
                    >

                    <button class="add-btn" onclick="addTask()">
                        + Add Task
                    </button>

                </div>

                <div id="reward">

                    <h2>🏆 Congratulations!</h2>

                    <p>You completed 5 tasks!</p>

                    <h3 id="quote"></h3>

                    <p>Keep going. You are doing great!</p>

                </div>

                <div class="card">

                    <h2>My Tasks</h2>

                    <div id="taskList"></div>

                </div>

            </div>

            <script>

                let tasks = JSON.parse(
                    localStorage.getItem("myTasks")
                ) || [];

                let lastReward = Number(
                    localStorage.getItem("lastReward")
                ) || 0;

                const quotes = [
                    "Great things never come from comfort zones.",
                    "Believe in yourself and keep moving forward.",
                    "Small progress is still progress.",
                    "Success is the result of daily effort.",
                    "Don't stop until you are proud.",
                    "Your only limit is your mind.",
                    "Dream big. Work hard. Stay focused.",
                    "One task at a time, one step closer to success."
                ];

                function saveTasks() {

                    localStorage.setItem(
                        "myTasks",
                        JSON.stringify(tasks)
                    );

                    localStorage.setItem(
                        "lastReward",
                        lastReward
                    );
                }

                function addTask() {

                    let name = document.getElementById(
                        "taskName"
                    ).value.trim();

                    let date = document.getElementById(
                        "taskDate"
                    ).value;

                    if (name === "" || date === "") {

                        alert("Please enter task and date/time!");

                        return;
                    }

                    tasks.push({

                        id: Date.now() + Math.random(),
                        name: name,
                        date: date,
                        completed: false

                    });

                    saveTasks();

                    document.getElementById(
                        "taskName"
                    ).value = "";

                    document.getElementById(
                        "taskDate"
                    ).value = "";

                    displayTasks();
                }

                function completeTask(id) {

                    let task = tasks.find(
                        t => t.id === id
                    );

                    if (!task || task.completed) {
                        return;
                    }

                    task.completed = true;

                    saveTasks();

                    let completedCount = tasks.filter(
                        t => t.completed
                    ).length;

                    if (
                        completedCount >= 5 &&
                        completedCount % 5 === 0 &&
                        completedCount > lastReward
                    ) {

                        showReward(completedCount);

                    }

                    displayTasks();
                }

                function showReward(count) {

                    let index = Math.floor(
                        Math.random() * quotes.length
                    );

                    document.getElementById(
                        "quote"
                    ).textContent = quotes[index];

                    document.getElementById(
                        "reward"
                    ).style.display = "block";

                    lastReward = count;

                    saveTasks();

                }

                function deleteTask(id) {

                    tasks = tasks.filter(
                        t => t.id !== id
                    );

                    saveTasks();

                    displayTasks();
                }

                function displayTasks() {

                    let list = document.getElementById(
                        "taskList"
                    );

                    list.innerHTML = "";

                    let completed = tasks.filter(
                        t => t.completed
                    ).length;

                    document.getElementById(
                        "total"
                    ).textContent = tasks.length;

                    document.getElementById(
                        "done"
                    ).textContent = completed;

                    document.getElementById(
                        "pending"
                    ).textContent = tasks.length - completed;

                    if (tasks.length === 0) {

                        list.innerHTML =
                            '<p class="empty">No tasks yet. Add your first task!</p>';

                        return;
                    }

                    let sortedTasks = [...tasks].sort(
                        (a, b) =>
                            new Date(a.date) - new Date(b.date)
                    );

                    sortedTasks.forEach(task => {

                        let div = document.createElement("div");

                        div.className = "task";

                        let title = document.createElement("strong");

                        title.textContent = task.name;

                        if (task.completed) {
                            title.classList.add("completed");
                        }

                        let date = document.createElement("small");

                        date.textContent =
                            "Date & Time: " +
                            new Date(task.date).toLocaleString();

                        div.appendChild(title);
                        div.appendChild(date);

                        if (!task.completed) {

                            let completeBtn =
                                document.createElement("button");

                            completeBtn.className = "complete-btn";

                            completeBtn.textContent = "Complete";

                            completeBtn.onclick = () =>
                                completeTask(task.id);

                            div.appendChild(completeBtn);

                        } else {

                            let status =
                                document.createElement("small");

                            status.textContent = "✓ Completed";

                            div.appendChild(status);
                        }

                        let deleteBtn =
                            document.createElement("button");

                        deleteBtn.className = "delete-btn";

                        deleteBtn.textContent = "Delete";

                        deleteBtn.onclick = () =>
                            deleteTask(task.id);

                        div.appendChild(deleteBtn);

                        list.appendChild(div);

                    });

                }

                displayTasks();

            </script>

            </body>
            </html>
            """;

            byte[] response = html.getBytes(
                StandardCharsets.UTF_8
            );

            exchange.getResponseHeaders().set(
                "Content-Type",
                "text/html; charset=UTF-8"
            );

            exchange.sendResponseHeaders(
                200, response.length
            );

            try (OutputStream os = exchange.getResponseBody()) {

                os.write(response);

            }

        });

        server.start();

        System.out.println(
            "Website is running at http://localhost:8080"
        );

    }
}

