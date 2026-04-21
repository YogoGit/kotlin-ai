import React from 'react';
import { Link, NavLink } from 'react-router-dom';
import styles from './NavBar.module.css';

export default function NavBar() {
  return (
    <nav className={styles.nav}>
      <Link to="/" className={styles.brand}>
        Expense Tracker
      </Link>
      <div className={styles.links}>
        <NavLink
          to="/"
          end
          className={({ isActive }) => (isActive ? styles.activeLink : styles.link)}
        >
          Expenses
        </NavLink>
        <NavLink
          to="/expenses/new"
          className={({ isActive }) => (isActive ? styles.activeLink : styles.link)}
        >
          Add Expense
        </NavLink>
      </div>
    </nav>
  );
}
