(function () {
    var slides = Array.prototype.slice.call(document.querySelectorAll('.slideshow .slide'));
    var counter = document.getElementById('slide-counter');
    var prevBtn = document.getElementById('prev-slide');
    var nextBtn = document.getElementById('next-slide');

    var data = slides.map(function (s) {
        var img = s.querySelector('img');
        return {
            src: img.getAttribute('src'),
            alt: img.getAttribute('alt'),
            author: s.querySelectorAll('.author').textContent
        };
    });

    var total = data.length;
    var current = 0;

    function render() {
        for (var i = 0; i < total; i++) {
            var item = data[(current + i) % total];
            var img = slides[i].querySelector('img');
            img.setAttribute('src', item.src);
            img.setAttribute('alt', item.alt);
            slides[i].querySelector('.slide-author').textContent = item.author;
        }
        counter.textContent = '0' + (current + 1) + ' / 0' + total;
    }
    
    prevBtn.addEventListener('click', function () {
        current = (current - 1 + total) % total;
        render();
    });
    nextBtn.addEventListener('click', function () {
        current = (current + 1) % total;
        render();
    });

    render();
})();