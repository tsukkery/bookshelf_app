document.getElementById("addListBtn").addEventListener("click", function (e) {
    e.preventDefault();

    fetch("/user/profile/add-list", {
        method: "POST",
        headers: {
            'Content-Type': 'application/json',
            'X-CSRF-TOKEN': document.querySelector('meta[name="_csrf"]')?.content || ''
        },
    }).then(() => {
        location.reload();
    });
});

function renameList(event, listId, currentName) {
    event.stopPropagation();

    const newName = prompt("Новое название списка:", currentName);

    if (!newName || newName === currentName) return;

    fetch("/user/profile/rename-list", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            [document.querySelector('meta[name="_csrf_header"]').content]:
            document.querySelector('meta[name="_csrf"]').content
        },
        body: JSON.stringify({
            id: listId,
            name: newName
        })
    }).then(() => location.reload());
}


function deleteList(event, listId) {
    event.stopPropagation();

    if (!confirm("Удалить список?")) return;

    fetch("/user/profile/delete-list", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            [document.querySelector('meta[name="_csrf_header"]').content]:
            document.querySelector('meta[name="_csrf"]').content
        },
        body: JSON.stringify({
            id: listId
        })
    }).then(() => location.reload());
}