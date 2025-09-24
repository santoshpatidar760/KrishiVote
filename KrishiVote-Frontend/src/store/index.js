import { configureStore } from '@reduxjs/toolkit';
import authReducer from './slices/authSlice';
import uiReducer from './slices/uiSlice';
import farmerReducer from './slices/farmerSlice';
import cropReducer from './slices/cropSlice';
import votingReducer from './slices/votingSlice';
import analyticsReducer from './slices/analyticsReducer';
import notificationReducer from './slices/notificationSlice';

export const store = configureStore({
  reducer: {
    auth: authReducer,
    ui: uiReducer,
    farmer: farmerReducer,
    crop: cropReducer,
    voting: votingReducer,
    analytics: analyticsReducer,
    notification: notificationReducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware({
      serializableCheck: {
        ignoredActions: ['ui/showConfirmDialog'],
        ignoredPaths: ['ui.confirmDialog.onConfirm'],
      },
    }),
});
