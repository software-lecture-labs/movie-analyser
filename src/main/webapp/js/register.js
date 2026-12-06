// Kayıt sayfası: formu doğrular, POST /users/register çağırır ve yeni id'yi gösterir.
// Kurallar register-logic.js'te.
(function () {
  'use strict';

  const logic = window.RegisterLogic;
  const fields = ['username', 'email', 'password'];

  const el = {
    formCard: document.getElementById('form-card'),
    form: document.getElementById('register-form'),
    username: document.getElementById('username'),
    email: document.getElementById('email'),
    password: document.getElementById('password'),
    submit: document.getElementById('submit-button'),
    message: document.getElementById('form-message'),
    result: document.getElementById('result'),
    createdId: document.getElementById('created-id')
  };

  function showMessage(text, kind) {
    el.message.textContent = text;
    el.message.className = 'message ' + (kind || '');
  }

  function showFieldErrors(errors) {
    fields.forEach(function (field) {
      document.getElementById(field + '-error').textContent = errors[field] || '';
    });
  }

  function readForm() {
    return {
      username: el.username.value,
      email: el.email.value,
      password: el.password.value
    };
  }

  async function onSubmit(event) {
    event.preventDefault();
    const input = readForm();
    const errors = logic.validate(input);
    showFieldErrors(errors);
    showMessage('');
    if (Object.keys(errors).length > 0) {
      return;
    }

    el.submit.disabled = true;
    try {
      const created = await window.Api.send('POST', '/users/register', logic.buildPayload(input));
      el.createdId.textContent = created.id;
      el.formCard.hidden = true;
      el.result.hidden = false;
    } catch (error) {
      const field = logic.fieldError(error.status, error.body);
      if (field) {
        showFieldErrors({ [field.field]: field.message });
      } else {
        showMessage(logic.describeError(error.status, error.body), 'error');
      }
    } finally {
      el.submit.disabled = false;
    }
  }

  el.form.addEventListener('submit', onSubmit);
}());
