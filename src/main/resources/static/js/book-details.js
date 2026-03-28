function initStarRating() {
    const stars = document.querySelectorAll('.stars-input i');
    let currentRating = 0;

    stars.forEach(star => {
        star.addEventListener('mouseover', function() {
            const rating = parseInt(this.getAttribute('data-value'));
            highlightStars(rating);
        });

        star.addEventListener('click', function() {
            currentRating = parseInt(this.getAttribute('data-value'));
            highlightStars(currentRating);

            submitRating(currentRating);
        });
    });

    document.querySelector('.stars-input').addEventListener('mouseleave', function() {
        highlightStars(currentRating);
    });

    function highlightStars(count) {
        stars.forEach(star => {
            const starValue = parseInt(star.getAttribute('data-value'));
            if (starValue <= count) {
                star.classList.add('active');
                star.style.color = '#ffc107';
            } else {
                star.classList.remove('active');
                star.style.color = '#ddd';
            }
        });

        const ratingText = document.getElementById('ratingText');
        if (count > 0) {
            ratingText.innerHTML = `Ваша оценка: <strong>${count}</strong>/5`;
        } else {
            ratingText.textContent = 'Нажмите на звезду для оценки';
        }
    }
}

function submitRating(rating) {
    const bookId = window.location.pathname.split('/').pop();

    fetch(`/api/book/${bookId}/rating`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-CSRF-TOKEN': document.querySelector('meta[name="_csrf"]').getAttribute('content')
        },
        body: JSON.stringify({ rating: rating })
    })
        .then(response => {
            if (response.ok) {
                showNotification('Оценка сохранена!', 'success');
            } else {
                showNotification('Ошибка при сохранении оценки', 'error');
            }
        })
        .catch(error => {
            console.error('Error:', error);
            showNotification('Ошибка соединения', 'error');
        });
}

function updateBookStatus(selectElement, bookId) {
    const status = selectElement.value;

    if (!status) return;

    fetch(`/api/book/${bookId}/status`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-CSRF-TOKEN': document.querySelector('meta[name="_csrf"]').getAttribute('content')
        },
        body: JSON.stringify({ status: status })
    })
        .then(response => {
            if (response.ok) {
                const statusText = selectElement.options[selectElement.selectedIndex].text;
                showNotification(`Книга добавлена в список: ${statusText}`, 'success');

                if (status === 'FINISHED') {
                    updateReadBooksCount();
                }
            } else {
                showNotification('Ошибка при обновлении статуса', 'error');
            }
        })
        .catch(error => {
            console.error('Error:', error);
            showNotification('Ошибка соединения', 'error');
        });
}

function likeReview(reviewId) {
    fetch(`/api/review/${reviewId}/like`, {
        method: 'POST',
        headers: {
            'X-CSRF-TOKEN': document.querySelector('meta[name="_csrf"]').getAttribute('content')
        }
    })
        .then(response => {
            if (response.ok) {
                return response.json();
            }
            throw new Error('Network response was not ok.');
        })
        .then(data => {
            const likeButton = document.querySelector(`button[onclick*="${reviewId}"]`);
            const likeCount = likeButton.querySelector('span');
            likeCount.textContent = data.newLikeCount;

            showNotification(data.message, 'success');
        })
        .catch(error => {
            console.error('Error:', error);
            showNotification('Ошибка при добавлении лайка', 'error');
        });
}

function showNotification(message, type = 'info') {
    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.innerHTML = `
        <span>${message}</span>
        <button onclick="this.parentElement.remove()">&times;</button>
    `;

    notification.style.cssText = `
        position: fixed;
        top: 100px;
        right: 20px;
        padding: 15px 20px;
        border-radius: 8px;
        color: white;
        z-index: 10000;
        min-width: 300px;
        max-width: 400px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        animation: slideIn 0.3s ease;
    `;

    if (type === 'success') {
        notification.style.background = 'linear-gradient(45deg, #2ecc71, #27ae60)';
    } else if (type === 'error') {
        notification.style.background = 'linear-gradient(45deg, #e74c3c, #c0392b)';
    } else {
        notification.style.background = 'linear-gradient(45deg, #3498db, #2980b9)';
    }

    notification.querySelector('button').style.cssText = `
        background: none;
        border: none;
        color: white;
        font-size: 20px;
        cursor: pointer;
        padding: 0;
        margin-left: 10px;
    `;

    document.body.appendChild(notification);

    setTimeout(() => {
        if (notification.parentElement) {
            notification.remove();
        }
    }, 5000);

    const style = document.createElement('style');
    style.textContent = `
        @keyframes slideIn {
            from {
                transform: translateX(100%);
                opacity: 0;
            }
            to {
                transform: translateX(0);
                opacity: 1;
            }
        }
    `;
    document.head.appendChild(style);
}

document.addEventListener('DOMContentLoaded', function() {
    if (document.querySelector('.stars-input')) {
        initStarRating();
    }

    const sortSelect = document.querySelector('.sort-select');
    if (sortSelect) {
        sortSelect.addEventListener('change', function() {
            sortReviews(this.value);
        });
    }

    updateReadBooksCount();
});

function sortReviews(criteria) {
    const reviewsList = document.querySelector('.reviews-list');
    const reviews = Array.from(reviewsList.children);

    reviews.sort((a, b) => {
        if (criteria === 'newest') {
            return new Date(b.dataset.date) - new Date(a.dataset.date);
        } else if (criteria === 'oldest') {
            return new Date(a.dataset.date) - new Date(b.dataset.date);
        } else if (criteria === 'highest') {
            return parseInt(b.dataset.rating) - parseInt(a.dataset.rating);
        } else if (criteria === 'lowest') {
            return parseInt(a.dataset.rating) - parseInt(b.dataset.rating);
        }
        return 0;
    });

    reviewsList.innerHTML = '';
    reviews.forEach(review => reviewsList.appendChild(review));
}

function updateReadBooksCount() {
    console.log('Updating read books count...');
}