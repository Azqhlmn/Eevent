<%@ page contentType="text/html;charset=UTF-8" language="java"
         import="java.util.List,com.ehadir.bean.Club,com.ehadir.bean.User,com.ehadir.util.HtmlUtil" %>
<%
    // Guard: admin sahaja
    if (!"admin".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
    // Data belum dimuat: minta servlet ambil dari database
    if (request.getAttribute("committeeList") == null) {
        request.getRequestDispatcher("/admin/adminCommitteeServlet").forward(request, response);
        return;
    }

    List<User> committeeList = (List<User>) request.getAttribute("committeeList");
    List<Club> clubs = (List<Club>) request.getAttribute("clubs");
    String ctx = request.getContextPath();

    String msg = request.getParameter("msg");
    String error = request.getParameter("error");
    String errorMessage = "";
    if (error != null) {
        if (error.equals("empty")) {
            errorMessage = "Please fill in all required fields.";
        } else if (error.equals("toolong")) {
            errorMessage = "Name and email must be 100 characters or less.";
        } else if (error.equals("email")) {
            errorMessage = "Email format is invalid.";
        } else if (error.equals("password")) {
            errorMessage = "Password must be at least 8 characters.";
        } else if (error.equals("duplicate")) {
            errorMessage = "This email is already registered.";
        } else if (error.equals("invalid")) {
            errorMessage = "Please select a valid club.";
        } else if (error.equals("hasevents")) {
            errorMessage = "This committee member has created events and cannot be deleted.";
        } else if (error.equals("notfound")) {
            errorMessage = "Account not found.";
        } else if (error.equals("system")) {
            errorMessage = "Unexpected system error occurred.";
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir - Manage Committee</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css" rel="stylesheet">
    <link href="<%= ctx %>/css/ehadir.css" rel="stylesheet">
</head>
<body class="eh-ui-body">
<jsp:include page="/admin/layout/topbar.jsp"/>

<div class="container-fluid">
    <div class="row">
        <div class="col-12 col-md-3 col-lg-2 py-4">
            <jsp:include page="/admin/layout/sidebar.jsp"/>
        </div>
        <div class="col-12 col-md-9 col-lg-10 py-4">
            <h2 class="fw-bold mb-1">Manage Committee</h2>
            <p class="eh-muted mb-4">Create accounts for club committee members and assign them to a club.</p>

            <% if ("added".equals(msg)) { %>
            <div class="alert alert-success rounded-4"><i class="fa-solid fa-circle-check me-2"></i>Committee account created.</div>
            <% } else if ("deleted".equals(msg)) { %>
            <div class="alert alert-success rounded-4"><i class="fa-solid fa-circle-check me-2"></i>Committee account deleted.</div>
            <% } %>
            <% if (!errorMessage.equals("")) { %>
            <div class="alert alert-danger rounded-4"><i class="fa-solid fa-circle-exclamation me-2"></i><%= errorMessage %></div>
            <% } %>

            <div class="eh-card card mb-4">
                <div class="card-body p-4">
                    <h5 class="fw-bold mb-3">Add Committee Member</h5>
                    <form action="<%= ctx %>/admin/addCommitteeServlet" method="post">
                        <div class="row g-3">
                            <div class="col-md-6 col-xl-3">
                                <label class="form-label">Full Name</label>
                                <input class="form-control" type="text" name="name" maxlength="100" required>
                            </div>
                            <div class="col-md-6 col-xl-3">
                                <label class="form-label">Email</label>
                                <input class="form-control" type="email" name="email" maxlength="100" required>
                            </div>
                            <div class="col-md-6 col-xl-3">
                                <label class="form-label">Password (min 8)</label>
                                <input class="form-control" type="password" name="password" minlength="8" required>
                            </div>
                            <div class="col-md-6 col-xl-3">
                                <label class="form-label">Club</label>
                                <select class="form-select" name="clubId" required>
                                    <option value="">-- Select club --</option>
                                    <% for (Club c : clubs) { %>
                                    <option value="<%= c.getClubId() %>"><%= HtmlUtil.esc(c.getClubName()) %></option>
                                    <% } %>
                                </select>
                            </div>
                        </div>
                        <button class="btn btn-eh-primary mt-3" type="submit">
                            <i class="fa-solid fa-user-plus me-2"></i>Create Account
                        </button>
                    </form>
                </div>
            </div>

            <div class="eh-card card">
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Name</th>
                                    <th>Email</th>
                                    <th>Club</th>
                                    <th class="text-end">Action</th>
                                </tr>
                            </thead>
                            <tbody>
                            <% if (committeeList.isEmpty()) { %>
                                <tr><td colspan="4" class="text-center eh-muted py-4">No committee accounts yet.</td></tr>
                            <% } %>
                            <% for (User u : committeeList) { %>
                                <tr>
                                    <td class="fw-bold"><%= HtmlUtil.esc(u.getName()) %></td>
                                    <td><%= HtmlUtil.esc(u.getEmail()) %></td>
                                    <td><%= HtmlUtil.esc(u.getClubName()) %></td>
                                    <td class="text-end">
                                        <form action="<%= ctx %>/admin/deleteCommitteeServlet" method="post" class="d-inline"
                                              onsubmit="return confirm('Delete this committee account?');">
                                            <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                            <button type="submit" class="btn btn-sm btn-outline-danger">
                                                <i class="fa-solid fa-trash me-1"></i>Delete
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>