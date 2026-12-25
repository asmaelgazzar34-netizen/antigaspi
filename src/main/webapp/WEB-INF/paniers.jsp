<%@ include file="haut.jspf" %>
<c:if test="${user.role=='COMMERCANT'}"><h2>${empty edition?'Publier':'Modifier'} un panier</h2>
<form method="post"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="id" value="${edition.id}">
<input name="titre" placeholder="Titre" value="<c:out value='${edition.titre}'/>" required>
<input name="prix" type="number" step="0.01" min="0.01" placeholder="Prix (DH)" value="${edition.prix}" required>
<input name="stock" type="number" min="0" placeholder="Stock" value="${edition.stock}" required>
<label>Retrait avant <input name="limite" type="datetime-local" value="${edition.limiteRetrait}" required></label>
<button>Enregistrer</button></form></c:if>
<p><form method="get"><input name="q" placeholder="Rechercher" value="<c:out value='${param.q}'/>"> <input name="max" type="number" min="0" step="0.01" placeholder="Prix max" value="<c:out value='${param.max}'/>"> <button>Filtrer</button></form></p>
<table><tr><th>Panier<th>Commerce<th>Prix<th>Stock<th>Retrait avant<th>Actions</tr>
<c:forEach var="p" items="${paniers}"><tr><td><c:out value="${p.titre}"/><td><c:out value="${p.commerce.nom}"/><td>${p.prix} DH<td>${p.stock}<td>${p.limiteRetrait}<td>
<c:if test="${user.role=='CLIENT'}"><form method="post" action="reservations"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="id" value="${p.id}"><button name="action" value="reserver">Reserver</button></form></c:if>
<c:if test="${user.role=='COMMERCANT'}"><a href="?modifier=${p.id}">Modifier</a> <form method="post"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="id" value="${p.id}"><button name="action" value="supprimer">Supprimer</button></form></c:if></c:forEach></table>
<c:if test="${empty paniers}"><p>Aucun panier pour le moment.</p></c:if>