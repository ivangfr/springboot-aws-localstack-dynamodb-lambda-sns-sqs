const DATE_FORMATTER = new Intl.DateTimeFormat("en-GB", {
  day: "2-digit",
  month: "short",
  year: "numeric",
  hour: "2-digit",
  minute: "2-digit",
  second: "2-digit",
  hour12: false,
});

let stompClient = null;

function connectToWebSocket() {
  if (stompClient !== null) {
    stompClient.disconnect();
    stompClient = null;
  }

  const socket = new SockJS("/news-websocket");
  stompClient = Stomp.over(socket);

  stompClient.connect(
    {},
    function (frame) {
      console.log("Connected: " + frame);
      setConnectionStatus(true);

      stompClient.subscribe("/topic/news", function (newsEvent) {
        const newsEventBody = JSON.parse(newsEvent.body);
        const news = newsEventBody.news;
        const action = newsEventBody.action;

        const existingNews = document.getElementById(news.id);
        if (action === "REMOVE" && existingNews) {
          existingNews.classList.add("news-flash");
          setTimeout(() => existingNews.remove(), 600);
        } else if (action === "INSERT" && !existingNews) {
          const newsItem = document.createElement("div");
          newsItem.id = news.id;
          newsItem.className = "news-insert p-5";

          const date = document.createElement("p");
          date.className = "mb-1 text-xs uppercase tracking-wide text-gray-500";
          date.textContent = DATE_FORMATTER.format(new Date(news.publishedAt));

          const title = document.createElement("h2");
          title.className = "text-lg font-semibold text-gray-100";
          title.textContent = news.title;

          newsItem.appendChild(date);
          newsItem.appendChild(title);

          const newsList = document.getElementById("newsList");
          newsList.prepend(newsItem);
        }
      });
    },
    function () {
      showDialog(
        "WebSocket Disconnected",
        "WebSocket is disconnected. Maybe, news-consumer is down or restarting"
      );
      setConnectionStatus(false);
    }
  );
}

function setConnectionStatus(connected) {
  const ping = document.querySelector(".conn-ping");
  const dot = document.querySelector(".conn-dot");
  if (connected) {
    ping.style.visibility = "visible";
    ping.classList.replace("bg-red-400", "bg-green-400");
    dot.classList.replace("bg-red-500", "bg-green-500");
  } else {
    ping.style.visibility = "hidden";
    ping.classList.replace("bg-green-400", "bg-red-400");
    dot.classList.replace("bg-green-500", "bg-red-500");
  }
}

function showDialog(header, description) {
  document.getElementById("alertHeader").textContent = header;
  document.getElementById("alertContent").textContent = description;
  document.getElementById("alertDialog").showModal();
}

document.addEventListener("DOMContentLoaded", function () {
  connectToWebSocket();

  document
    .querySelector(".connWebSocket")
    .addEventListener("click", function () {
      connectToWebSocket();
    });
});
