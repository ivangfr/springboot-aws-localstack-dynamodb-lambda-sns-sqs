let stompClient = null

function connectToWebSocket() {
    if (stompClient !== null) {
        stompClient.disconnect()
        stompClient = null
    }

    const socket = new SockJS('/news-websocket')
    stompClient = Stomp.over(socket)

    stompClient.connect({},
        function (frame) {
            console.log('Connected: ' + frame)
            $('.connWebSocket').find('i').removeClass('red').addClass('green')

            stompClient.subscribe('/topic/news', function (newsEvent) {
                const newsEventBody = JSON.parse(newsEvent.body)
                const news = newsEventBody.news
                const action = newsEventBody.action

                const $news = $(document.getElementById(news.id))
                if (action === 'REMOVE' && $news.length !== 0) {
                    $news.transition({
                        animation: 'flash',
                        onComplete: function() {
                          $news.remove()
                        }
                      }
                    )
                } else if (action === 'INSERT' && $news.length === 0) {
                    const $newsItem = $('<div>', { class: 'item', id: news.id })
                        .append($('<div>', { class: 'content' })
                            .append($('<div>', { class: 'meta' })
                                .append($('<span>').text(moment(news.publishedAt).format("DD-MMM-YYYY HH:mm:ss"))))
                            .append($('<div>', { class: 'ui divider' }))
                            .append($('<div>', { class: 'ui big header' }).text(news.title)))
                    $('#newsList').prepend($newsItem)
                    $newsItem.transition('glow')
                }
            })
        },
        function() {
            showModal($('.modal.alert'), 'WebSocket Disconnected', 'WebSocket is disconnected. Maybe, news-consumer is down or restarting')
            $('.connWebSocket').find('i').removeClass('green').addClass('red')
        }
     )
}

function showModal($modal, header, description) {
    $modal.find('.header').text(header)
    $modal.find('.content').text(description)
    $modal.modal('show')
}

$(function () {
    connectToWebSocket()

    $('.connWebSocket').click(function() {
        connectToWebSocket()
    })
})
