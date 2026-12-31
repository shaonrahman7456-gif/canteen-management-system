// Script to handle form submission for adding food
document.getElementById('add-food-form').addEventListener('submit', function(event) {
    event.preventDefault();

    const foodName = document.getElementById('foodName').value;
    const category = document.getElementById('category').value;
    const price = document.getElementById('price').value;
    const rating = document.getElementById('rating').value;
    const stock = document.getElementById('stock').value;

    const foodData = {
        foodName,
        category,
        price,
        rating,
        stock
    };

    fetch('/api/foods/add', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(foodData)
    })
    .then(response => response.json())
    .then(data => {
        alert('Food added successfully!');
        // Optionally, redirect or reset form here
    })
    .catch(error => console.error('Error:', error));
});

// Script to fetch and display the list of foods
window.onload = function() {
    fetch('/api/foods/list')
        .then(response => response.json())
        .then(data => {
            const foodListContainer = document.getElementById('food-list');
            foodListContainer.innerHTML = ''; // Clear existing content

            data.forEach(food => {
                const foodElement = document.createElement('div');
                foodElement.classList.add('food-item');
                foodElement.innerHTML = `
                    <h3>${food.foodName}</h3>
                    <p>Category: ${food.category}</p>
                    <p>Price: $${food.price}</p>
                    <p>Rating: ${food.rating} stars</p>
                    <p>Stock: ${food.stock}</p>
                `;
                foodListContainer.appendChild(foodElement);
            });
        })
        .catch(error => console.error('Error:', error));
};
