// Accessible client-side validation & status feedback for Assignment 10 registration form
(function () {
  const form = document.getElementById("registration-form");
  const feedback = document.getElementById("form-feedback");

  if (!form || !feedback) return;

  form.addEventListener("submit", function (event) {
    event.preventDefault();
    form.classList.add("was-validated");

    if (!form.checkValidity()) {
      feedback.hidden = false;
      feedback.className = "form-feedback is-error";
      feedback.textContent = "Please complete all required fields with valid values before submitting.";

      const firstInvalid = form.querySelector(":invalid");
      if (firstInvalid) {
        firstInvalid.focus();
      }
      return;
    }

    const name = document.getElementById("fullName").value.trim();
    const dept = document.getElementById("department").value;
    const semester = document.getElementById("semester").value;
    const mode = form.querySelector('input[name="studyMode"]:checked')?.value || "In-Person";

    feedback.hidden = false;
    feedback.className = "form-feedback is-success";
    feedback.textContent =
      `Registration received for ${name} (${dept}, Semester ${semester}, ${mode}).`;
    form.reset();
    form.classList.remove("was-validated");
  });

  form.addEventListener("reset", function () {
    form.classList.remove("was-validated");
    feedback.hidden = true;
    feedback.textContent = "";
  });
})();
