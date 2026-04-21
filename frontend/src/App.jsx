import React from 'react';
import { Routes, Route } from 'react-router-dom';
import NavBar from './components/NavBar';
import ExpenseListPage from './components/ExpenseListPage';
import ExpenseDetailPage from './components/ExpenseDetailPage';
import AddExpensePage from './components/AddExpensePage';
import EditExpensePage from './components/EditExpensePage';

export default function App() {
  return (
    <>
      <NavBar />
      <Routes>
        <Route path="/" element={<ExpenseListPage />} />
        <Route path="/expenses/new" element={<AddExpensePage />} />
        <Route path="/expenses/:id" element={<ExpenseDetailPage />} />
        <Route path="/expenses/:id/edit" element={<EditExpensePage />} />
      </Routes>
    </>
  );
}
