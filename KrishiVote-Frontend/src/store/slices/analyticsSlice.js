import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  data: null,
  loading: false,
  error: null,
  selectedTimeRange: '3M',
  selectedRegion: null,
  selectedCrops: [],
  dashboardMetrics: {
    totalPolls: 0,
    totalVotes: 0,
    activeFarmers: 0,
    topPerformingCrop: '',
    averageParticipation: 0,
  },
  reports: [],
};

const analyticsSlice = createSlice({
  name: 'analytics',
  initialState,
  reducers: {
    setLoading: (state, action) => {
      state.loading = action.payload;
    },
    setError: (state, action) => {
      state.error = action.payload;
    },
    setAnalyticsData: (state, action) => {
      state.data = action.payload;
    },
    setTimeRange: (state, action) => {
      state.selectedTimeRange = action.payload;
    },
    setSelectedRegion: (state, action) => {
      state.selectedRegion = action.payload;
    },
    setSelectedCrops: (state, action) => {
      state.selectedCrops = action.payload;
    },
    addSelectedCrop: (state, action) => {
      if (!state.selectedCrops.includes(action.payload)) {
        state.selectedCrops.push(action.payload);
      }
    },
    removeSelectedCrop: (state, action) => {
      state.selectedCrops = state.selectedCrops.filter(id => id !== action.payload);
    },
    setDashboardMetrics: (state, action) => {
      state.dashboardMetrics = action.payload;
    },
    setReports: (state, action) => {
      state.reports = action.payload;
    },
    addReport: (state, action) => {
      state.reports.unshift(action.payload);
    },
    clearSelection: (state) => {
      state.selectedRegion = null;
      state.selectedCrops = [];
    },
    resetFilters: (state) => {
      state.selectedTimeRange = '3M';
      state.selectedRegion = null;
      state.selectedCrops = [];
    },
  },
});

export const {
  setLoading,
  setError,
  setAnalyticsData,
  setTimeRange,
  setSelectedRegion,
  setSelectedCrops,
  addSelectedCrop,
  removeSelectedCrop,
  setDashboardMetrics,
  setReports,
  addReport,
  clearSelection,
  resetFilters,
} = analyticsSlice.actions;

export default analyticsSlice.reducer;
